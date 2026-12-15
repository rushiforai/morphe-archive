.class public final Laalq;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Ljava/lang/Object;

.field public b:Ljava/lang/Object;

.field public c:Ljava/lang/Object;

.field public d:Ljava/lang/Object;

.field public e:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 25
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lgrj;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Lgrj;->a:Lgrd;

    .line 5
    .line 6
    iput-object v0, p0, Laalq;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iget-object v0, p1, Lgrj;->b:Lgrh;

    .line 9
    .line 10
    iput-object v0, p0, Laalq;->a:Ljava/lang/Object;

    .line 11
    .line 12
    iget-object v0, p1, Lgrj;->c:Lgri;

    .line 13
    .line 14
    iput-object v0, p0, Laalq;->e:Ljava/lang/Object;

    .line 15
    .line 16
    iget-object v0, p1, Lgrj;->d:Lgrf;

    .line 17
    .line 18
    iput-object v0, p0, Laalq;->d:Ljava/lang/Object;

    .line 19
    .line 20
    iget-object p1, p1, Lgrj;->e:Lgrc;

    .line 21
    .line 22
    iput-object p1, p0, Laalq;->b:Ljava/lang/Object;

    .line 23
    .line 24
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;[Ljava/lang/String;)V
    .locals 0

    .line 26
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laalq;->e:Ljava/lang/Object;

    iput-object p2, p0, Laalq;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([B[B)V
    .locals 0

    .line 27
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    move-result-object p1

    iput-object p1, p0, Laalq;->c:Ljava/lang/Object;

    return-void
.end method

.method private final x(Ljava/util/List;Lwrg;)V
    .locals 4

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Laalq;->e:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast v1, Ljava/lang/String;

    .line 9
    .line 10
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-nez v1, :cond_0

    .line 15
    .line 16
    iget-object v1, p0, Laalq;->e:Ljava/lang/Object;

    .line 17
    .line 18
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    :cond_0
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-eqz v1, :cond_3

    .line 30
    .line 31
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    check-cast v1, Lrea;

    .line 36
    .line 37
    sget-object v2, Lrea;->a:Lwrg;

    .line 38
    .line 39
    iget-object v2, v1, Lrea;->d:Ljava/lang/String;

    .line 40
    .line 41
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 42
    .line 43
    .line 44
    move-result v3

    .line 45
    if-nez v3, :cond_1

    .line 46
    .line 47
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    :cond_1
    iget-object v1, v1, Lrea;->e:[Ljava/lang/String;

    .line 51
    .line 52
    array-length v2, v1

    .line 53
    if-lez v2, :cond_2

    .line 54
    .line 55
    iget-object v2, p0, Laalq;->c:Ljava/lang/Object;

    .line 56
    .line 57
    check-cast v2, [Ljava/lang/Object;

    .line 58
    .line 59
    const-class v3, Ljava/lang/String;

    .line 60
    .line 61
    invoke-static {v2, v1, v3}, Lxku;->v([Ljava/lang/Object;[Ljava/lang/Object;Ljava/lang/Class;)[Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    check-cast v1, [Ljava/lang/String;

    .line 66
    .line 67
    iput-object v1, p0, Laalq;->c:Ljava/lang/Object;

    .line 68
    .line 69
    :cond_2
    goto :goto_0

    .line 70
    :cond_3
    invoke-virtual {p2, v0}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    iput-object p1, p0, Laalq;->e:Ljava/lang/Object;

    .line 75
    .line 76
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 77
    .line 78
    .line 79
    move-result p1

    .line 80
    const/4 p2, 0x1

    .line 81
    if-le p1, p2, :cond_4

    .line 82
    .line 83
    iget-object p1, p0, Laalq;->e:Ljava/lang/Object;

    .line 84
    .line 85
    new-array p2, p2, [Ljava/lang/Object;

    .line 86
    .line 87
    const/4 v0, 0x0

    .line 88
    aput-object p1, p2, v0

    .line 89
    .line 90
    const-string p1, "(%s)"

    .line 91
    .line 92
    invoke-static {p1, p2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object p1

    .line 96
    iput-object p1, p0, Laalq;->e:Ljava/lang/Object;

    .line 97
    .line 98
    :cond_4
    return-void
.end method


# virtual methods
.method public final a()Lsse;
    .locals 10

    .line 1
    iget-object v0, p0, Laalq;->a:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Laalq;->b:Ljava/lang/Object;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-object v2, p0, Laalq;->e:Ljava/lang/Object;

    .line 10
    .line 11
    if-eqz v2, :cond_0

    .line 12
    .line 13
    iget-object v3, p0, Laalq;->d:Ljava/lang/Object;

    .line 14
    .line 15
    if-eqz v3, :cond_0

    .line 16
    .line 17
    new-instance v4, Lsse;

    .line 18
    .line 19
    iget-object p0, p0, Laalq;->c:Ljava/lang/Object;

    .line 20
    .line 21
    move-object v9, p0

    .line 22
    check-cast v9, Lj$/util/Optional;

    .line 23
    .line 24
    move-object v8, v3

    .line 25
    check-cast v8, Ladog;

    .line 26
    .line 27
    move-object v7, v2

    .line 28
    check-cast v7, Lssh;

    .line 29
    .line 30
    move-object v6, v1

    .line 31
    check-cast v6, Lkxw;

    .line 32
    .line 33
    move-object v5, v0

    .line 34
    check-cast v5, Lkxw;

    .line 35
    .line 36
    invoke-direct/range {v4 .. v9}, Lsse;-><init>(Lkxw;Lkxw;Lssh;Ladog;Lj$/util/Optional;)V

    .line 37
    .line 38
    .line 39
    return-object v4

    .line 40
    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;

    .line 41
    .line 42
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 43
    .line 44
    .line 45
    iget-object v1, p0, Laalq;->a:Ljava/lang/Object;

    .line 46
    .line 47
    if-nez v1, :cond_1

    .line 48
    .line 49
    const-string v1, " textToCommit"

    .line 50
    .line 51
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 52
    .line 53
    .line 54
    :cond_1
    iget-object v1, p0, Laalq;->b:Ljava/lang/Object;

    .line 55
    .line 56
    if-nez v1, :cond_2

    .line 57
    .line 58
    const-string v1, " composingText"

    .line 59
    .line 60
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    :cond_2
    iget-object v1, p0, Laalq;->e:Ljava/lang/Object;

    .line 64
    .line 65
    if-nez v1, :cond_3

    .line 66
    .line 67
    const-string v1, " newState"

    .line 68
    .line 69
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 70
    .line 71
    .line 72
    :cond_3
    iget-object p0, p0, Laalq;->d:Ljava/lang/Object;

    .line 73
    .line 74
    if-nez p0, :cond_4

    .line 75
    .line 76
    const-string p0, " formattingLog"

    .line 77
    .line 78
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 79
    .line 80
    .line 81
    :cond_4
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 82
    .line 83
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    const-string v1, "Missing required properties:"

    .line 88
    .line 89
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    throw p0
.end method

.method public final b(Lkxw;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Laalq;->b:Ljava/lang/Object;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null composingText"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final c(Ladog;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Laalq;->d:Ljava/lang/Object;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null formattingLog"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final d(Lj$/util/Optional;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Laalq;->c:Ljava/lang/Object;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null suffixCommand"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final e(Lkxw;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Laalq;->a:Ljava/lang/Object;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null textToCommit"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final f(Ljava/lang/String;)V
    .locals 0

    .line 1
    iput-object p1, p0, Laalq;->d:Ljava/lang/Object;

    .line 2
    .line 3
    return-void
.end method

.method public final g()Lroz;
    .locals 11

    .line 1
    iget-object v0, p0, Laalq;->b:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Laalq;->e:Ljava/lang/Object;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-object v2, p0, Laalq;->d:Ljava/lang/Object;

    .line 10
    .line 11
    if-eqz v2, :cond_0

    .line 12
    .line 13
    iget-object v3, p0, Laalq;->c:Ljava/lang/Object;

    .line 14
    .line 15
    if-eqz v3, :cond_0

    .line 16
    .line 17
    iget-object v4, p0, Laalq;->a:Ljava/lang/Object;

    .line 18
    .line 19
    if-eqz v4, :cond_0

    .line 20
    .line 21
    new-instance v5, Lroz;

    .line 22
    .line 23
    move-object v10, v4

    .line 24
    check-cast v10, Lqnt;

    .line 25
    .line 26
    move-object v9, v3

    .line 27
    check-cast v9, Ljava/lang/String;

    .line 28
    .line 29
    move-object v8, v2

    .line 30
    check-cast v8, Ljava/lang/String;

    .line 31
    .line 32
    move-object v7, v1

    .line 33
    check-cast v7, Ljava/lang/String;

    .line 34
    .line 35
    move-object v6, v0

    .line 36
    check-cast v6, Ljava/lang/String;

    .line 37
    .line 38
    invoke-direct/range {v5 .. v10}, Lroz;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lqnt;)V

    .line 39
    .line 40
    .line 41
    return-object v5

    .line 42
    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;

    .line 43
    .line 44
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 45
    .line 46
    .line 47
    iget-object v1, p0, Laalq;->b:Ljava/lang/Object;

    .line 48
    .line 49
    if-nez v1, :cond_1

    .line 50
    .line 51
    const-string v1, " apiKey"

    .line 52
    .line 53
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    :cond_1
    iget-object v1, p0, Laalq;->e:Ljava/lang/Object;

    .line 57
    .line 58
    if-nez v1, :cond_2

    .line 59
    .line 60
    const-string v1, " clientKey"

    .line 61
    .line 62
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 63
    .line 64
    .line 65
    :cond_2
    iget-object v1, p0, Laalq;->d:Ljava/lang/Object;

    .line 66
    .line 67
    if-nez v1, :cond_3

    .line 68
    .line 69
    const-string v1, " baseUrl"

    .line 70
    .line 71
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 72
    .line 73
    .line 74
    :cond_3
    iget-object v1, p0, Laalq;->c:Ljava/lang/Object;

    .line 75
    .line 76
    if-nez v1, :cond_4

    .line 77
    .line 78
    const-string v1, " contentFilterLevel"

    .line 79
    .line 80
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 81
    .line 82
    .line 83
    :cond_4
    iget-object p0, p0, Laalq;->a:Ljava/lang/Object;

    .line 84
    .line 85
    if-nez p0, :cond_5

    .line 86
    .line 87
    const-string p0, " priority"

    .line 88
    .line 89
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 90
    .line 91
    .line 92
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 93
    .line 94
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    const-string v1, "Missing required properties:"

    .line 99
    .line 100
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    throw p0
.end method

.method public final varargs h([Lrea;)V
    .locals 1

    .line 1
    invoke-static {p1}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    sget-object v0, Lrea;->a:Lwrg;

    .line 6
    .line 7
    invoke-direct {p0, p1, v0}, Laalq;->x(Ljava/util/List;Lwrg;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final i(I)V
    .locals 1

    .line 1
    const/4 v0, -0x1

    .line 2
    if-ne p1, v0, :cond_0

    .line 3
    .line 4
    const/4 p1, 0x0

    .line 5
    goto :goto_0

    .line 6
    :cond_0
    invoke-static {p1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    :goto_0
    iput-object p1, p0, Laalq;->b:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public final j(Z)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq v0, p1, :cond_0

    .line 3
    .line 4
    const-string p1, "_timestamp_"

    .line 5
    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const-string p1, "_timestamp_ DESC"

    .line 8
    .line 9
    :goto_0
    iput-object p1, p0, Laalq;->d:Ljava/lang/Object;

    .line 10
    .line 11
    return-void
.end method

.method public final varargs k(Ljava/lang/String;Lrdz;[Ljava/lang/String;)V
    .locals 6

    .line 1
    sget-object v0, Lrdz;->m:Lrdz;

    .line 2
    .line 3
    if-eq p2, v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lrdz;->n:Lrdz;

    .line 6
    .line 7
    if-eq p2, v0, :cond_0

    .line 8
    .line 9
    array-length v0, p3

    .line 10
    if-gtz v0, :cond_0

    .line 11
    .line 12
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 13
    .line 14
    const-string p1, "Values array needs to have at least 1 element."

    .line 15
    .line 16
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    throw p0

    .line 20
    :cond_0
    invoke-virtual {p2}, Lrdz;->ordinal()I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    const-string v1, "%s %s ?"

    .line 25
    .line 26
    const/4 v2, 0x2

    .line 27
    const/4 v3, 0x0

    .line 28
    const/4 v4, 0x1

    .line 29
    packed-switch v0, :pswitch_data_0

    .line 30
    .line 31
    .line 32
    array-length v0, p3

    .line 33
    if-gt v0, v4, :cond_a

    .line 34
    .line 35
    iget-object p2, p2, Lrdz;->q:Ljava/lang/String;

    .line 36
    .line 37
    new-array v0, v2, [Ljava/lang/Object;

    .line 38
    .line 39
    aput-object p1, v0, v3

    .line 40
    .line 41
    aput-object p2, v0, v4

    .line 42
    .line 43
    const-string p1, "%s%s?"

    .line 44
    .line 45
    invoke-static {p1, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    iput-object p1, p0, Laalq;->e:Ljava/lang/Object;

    .line 50
    .line 51
    goto/16 :goto_1

    .line 52
    .line 53
    :pswitch_0
    array-length p2, p3

    .line 54
    const/4 v0, 0x4

    .line 55
    if-ne p2, v0, :cond_1

    .line 56
    .line 57
    new-array p2, v4, [Ljava/lang/Object;

    .line 58
    .line 59
    aput-object p1, p2, v3

    .line 60
    .line 61
    const-string p1, "(%s + ?) %% ? BETWEEN CAST(? as INTEGER) AND CAST(? as INTEGER)"

    .line 62
    .line 63
    invoke-static {p1, p2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    iput-object p1, p0, Laalq;->e:Ljava/lang/Object;

    .line 68
    .line 69
    goto/16 :goto_1

    .line 70
    .line 71
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 72
    .line 73
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    new-array p2, v4, [Ljava/lang/Object;

    .line 78
    .line 79
    aput-object p1, p2, v3

    .line 80
    .line 81
    const-string p1, "Operator \'DELTA_MOD_BETWEEN\' needs 4 values, but actually %d values."

    .line 82
    .line 83
    invoke-static {p1, p2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object p1

    .line 87
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    throw p0

    .line 91
    :pswitch_1
    array-length p2, p3

    .line 92
    if-gt p2, v4, :cond_2

    .line 93
    .line 94
    new-array p2, v4, [Ljava/lang/Object;

    .line 95
    .line 96
    aput-object p1, p2, v3

    .line 97
    .line 98
    const-string p1, "(\',\' || %s || \',\') LIKE ?"

    .line 99
    .line 100
    invoke-static {p1, p2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    iput-object p1, p0, Laalq;->e:Ljava/lang/Object;

    .line 105
    .line 106
    aget-object p1, p3, v3

    .line 107
    .line 108
    new-instance p2, Ljava/lang/StringBuilder;

    .line 109
    .line 110
    const-string v0, "%,"

    .line 111
    .line 112
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 116
    .line 117
    .line 118
    const-string p1, ",%"

    .line 119
    .line 120
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 121
    .line 122
    .line 123
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object p1

    .line 127
    aput-object p1, p3, v3

    .line 128
    .line 129
    goto/16 :goto_1

    .line 130
    .line 131
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 132
    .line 133
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 134
    .line 135
    .line 136
    move-result-object p1

    .line 137
    new-array p2, v4, [Ljava/lang/Object;

    .line 138
    .line 139
    aput-object p1, p2, v3

    .line 140
    .line 141
    const-string p1, "Operator \'FIND_IN_SET\' needs 1 value, but actually %d values."

    .line 142
    .line 143
    invoke-static {p1, p2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object p1

    .line 147
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    throw p0

    .line 151
    :pswitch_2
    array-length v0, p3

    .line 152
    if-gtz v0, :cond_3

    .line 153
    .line 154
    iget-object p2, p2, Lrdz;->q:Ljava/lang/String;

    .line 155
    .line 156
    new-array v0, v2, [Ljava/lang/Object;

    .line 157
    .line 158
    aput-object p1, v0, v3

    .line 159
    .line 160
    aput-object p2, v0, v4

    .line 161
    .line 162
    const-string p1, "%s %s"

    .line 163
    .line 164
    invoke-static {p1, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object p1

    .line 168
    iput-object p1, p0, Laalq;->e:Ljava/lang/Object;

    .line 169
    .line 170
    goto/16 :goto_1

    .line 171
    .line 172
    :cond_3
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 173
    .line 174
    iget-object p1, p2, Lrdz;->q:Ljava/lang/String;

    .line 175
    .line 176
    new-array p2, v4, [Ljava/lang/Object;

    .line 177
    .line 178
    aput-object p1, p2, v3

    .line 179
    .line 180
    const-string p1, "Operator \'%s\' doesn\'t support values."

    .line 181
    .line 182
    invoke-static {p1, p2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 183
    .line 184
    .line 185
    move-result-object p1

    .line 186
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 187
    .line 188
    .line 189
    throw p0

    .line 190
    :pswitch_3
    array-length v0, p3

    .line 191
    if-gt v0, v4, :cond_4

    .line 192
    .line 193
    iget-object p2, p2, Lrdz;->q:Ljava/lang/String;

    .line 194
    .line 195
    new-array v0, v2, [Ljava/lang/Object;

    .line 196
    .line 197
    aput-object p1, v0, v3

    .line 198
    .line 199
    aput-object p2, v0, v4

    .line 200
    .line 201
    invoke-static {v1, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 202
    .line 203
    .line 204
    move-result-object p1

    .line 205
    iput-object p1, p0, Laalq;->e:Ljava/lang/Object;

    .line 206
    .line 207
    goto/16 :goto_1

    .line 208
    .line 209
    :cond_4
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 210
    .line 211
    iget-object p1, p2, Lrdz;->q:Ljava/lang/String;

    .line 212
    .line 213
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 214
    .line 215
    .line 216
    move-result-object p2

    .line 217
    new-array p3, v2, [Ljava/lang/Object;

    .line 218
    .line 219
    aput-object p1, p3, v3

    .line 220
    .line 221
    aput-object p2, p3, v4

    .line 222
    .line 223
    const-string p1, "Operator \'%s\' needs 1 value, but actually %d values."

    .line 224
    .line 225
    invoke-static {p1, p3}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 226
    .line 227
    .line 228
    move-result-object p1

    .line 229
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 230
    .line 231
    .line 232
    throw p0

    .line 233
    :pswitch_4
    array-length v0, p3

    .line 234
    if-gt v0, v2, :cond_6

    .line 235
    .line 236
    if-ne v0, v4, :cond_5

    .line 237
    .line 238
    iget-object p2, p2, Lrdz;->q:Ljava/lang/String;

    .line 239
    .line 240
    new-array v0, v2, [Ljava/lang/Object;

    .line 241
    .line 242
    aput-object p1, v0, v3

    .line 243
    .line 244
    aput-object p2, v0, v4

    .line 245
    .line 246
    invoke-static {v1, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 247
    .line 248
    .line 249
    move-result-object p1

    .line 250
    iput-object p1, p0, Laalq;->e:Ljava/lang/Object;

    .line 251
    .line 252
    goto/16 :goto_1

    .line 253
    .line 254
    :cond_5
    iget-object p2, p2, Lrdz;->q:Ljava/lang/String;

    .line 255
    .line 256
    new-array v0, v2, [Ljava/lang/Object;

    .line 257
    .line 258
    aput-object p1, v0, v3

    .line 259
    .line 260
    aput-object p2, v0, v4

    .line 261
    .line 262
    const-string p1, "%s %s ? ESCAPE ?"

    .line 263
    .line 264
    invoke-static {p1, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 265
    .line 266
    .line 267
    move-result-object p1

    .line 268
    iput-object p1, p0, Laalq;->e:Ljava/lang/Object;

    .line 269
    .line 270
    goto :goto_1

    .line 271
    :cond_6
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 272
    .line 273
    iget-object p1, p2, Lrdz;->q:Ljava/lang/String;

    .line 274
    .line 275
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 276
    .line 277
    .line 278
    move-result-object p2

    .line 279
    new-array p3, v2, [Ljava/lang/Object;

    .line 280
    .line 281
    aput-object p1, p3, v3

    .line 282
    .line 283
    aput-object p2, p3, v4

    .line 284
    .line 285
    const-string p1, "Operator \'%s\' needs 1 or 2 values, but actually %d values."

    .line 286
    .line 287
    invoke-static {p1, p3}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 288
    .line 289
    .line 290
    move-result-object p1

    .line 291
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 292
    .line 293
    .line 294
    throw p0

    .line 295
    :pswitch_5
    array-length p2, p3

    .line 296
    if-ne p2, v2, :cond_7

    .line 297
    .line 298
    new-array p2, v4, [Ljava/lang/Object;

    .line 299
    .line 300
    aput-object p1, p2, v3

    .line 301
    .line 302
    const-string p1, "%s BETWEEN ? AND ?"

    .line 303
    .line 304
    invoke-static {p1, p2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 305
    .line 306
    .line 307
    move-result-object p1

    .line 308
    iput-object p1, p0, Laalq;->e:Ljava/lang/Object;

    .line 309
    .line 310
    goto :goto_1

    .line 311
    :cond_7
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 312
    .line 313
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 314
    .line 315
    .line 316
    move-result-object p1

    .line 317
    new-array p2, v4, [Ljava/lang/Object;

    .line 318
    .line 319
    aput-object p1, p2, v3

    .line 320
    .line 321
    const-string p1, "Operator \'BETWEEN\' needs 2 values, but actually %d value(s)."

    .line 322
    .line 323
    invoke-static {p1, p2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 324
    .line 325
    .line 326
    move-result-object p1

    .line 327
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 328
    .line 329
    .line 330
    throw p0

    .line 331
    :pswitch_6
    array-length p2, p3

    .line 332
    sget-object v0, Lrea;->a:Lwrg;

    .line 333
    .line 334
    new-instance v0, Ljava/lang/StringBuilder;

    .line 335
    .line 336
    const-string v1, "("

    .line 337
    .line 338
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 339
    .line 340
    .line 341
    move v1, v3

    .line 342
    :goto_0
    if-ge v1, p2, :cond_9

    .line 343
    .line 344
    const/16 v5, 0x3f

    .line 345
    .line 346
    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 347
    .line 348
    .line 349
    add-int/lit8 v5, p2, -0x1

    .line 350
    .line 351
    if-eq v1, v5, :cond_8

    .line 352
    .line 353
    const/16 v5, 0x2c

    .line 354
    .line 355
    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 356
    .line 357
    .line 358
    :cond_8
    add-int/lit8 v1, v1, 0x1

    .line 359
    .line 360
    goto :goto_0

    .line 361
    :cond_9
    const/16 p2, 0x29

    .line 362
    .line 363
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 364
    .line 365
    .line 366
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 367
    .line 368
    .line 369
    move-result-object p2

    .line 370
    new-array v0, v2, [Ljava/lang/Object;

    .line 371
    .line 372
    aput-object p1, v0, v3

    .line 373
    .line 374
    aput-object p2, v0, v4

    .line 375
    .line 376
    const-string p1, "%s IN %s"

    .line 377
    .line 378
    invoke-static {p1, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 379
    .line 380
    .line 381
    move-result-object p1

    .line 382
    iput-object p1, p0, Laalq;->e:Ljava/lang/Object;

    .line 383
    .line 384
    :goto_1
    iput-object p3, p0, Laalq;->c:Ljava/lang/Object;

    .line 385
    .line 386
    return-void

    .line 387
    :cond_a
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 388
    .line 389
    iget-object p1, p2, Lrdz;->q:Ljava/lang/String;

    .line 390
    .line 391
    new-array p2, v4, [Ljava/lang/Object;

    .line 392
    .line 393
    aput-object p1, p2, v3

    .line 394
    .line 395
    const-string p1, "Operator \'%s\' only supports 1 value."

    .line 396
    .line 397
    invoke-static {p1, p2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 398
    .line 399
    .line 400
    move-result-object p1

    .line 401
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 402
    .line 403
    .line 404
    throw p0

    .line 405
    :pswitch_data_0
    .packed-switch 0x6
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final varargs l(Ljava/lang/String;Lrdz;[Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-static {p1, p2, p3}, Lrea;->b(Ljava/lang/String;Lrdz;[Ljava/lang/String;)Laalq;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    const/4 p2, 0x1

    .line 6
    new-array p2, p2, [Laalq;

    .line 7
    .line 8
    const/4 p3, 0x0

    .line 9
    aput-object p1, p2, p3

    .line 10
    .line 11
    invoke-virtual {p0, p2}, Laalq;->w([Laalq;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final m(Ljava/util/Collection;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    new-array v0, v0, [Lrea;

    .line 3
    .line 4
    invoke-interface {p1, v0}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    check-cast p1, [Lrea;

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Laalq;->h([Lrea;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final varargs n(Ljava/lang/String;Lrdz;[Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-static {p1, p2, p3}, Lrea;->b(Ljava/lang/String;Lrdz;[Ljava/lang/String;)Laalq;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    const/4 p2, 0x1

    .line 6
    new-array p2, p2, [Laalq;

    .line 7
    .line 8
    const/4 p3, 0x0

    .line 9
    aput-object p1, p2, p3

    .line 10
    .line 11
    invoke-static {p2}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    new-instance p2, Lqbv;

    .line 16
    .line 17
    const/4 p3, 0x5

    .line 18
    invoke-direct {p2, p3}, Lqbv;-><init>(I)V

    .line 19
    .line 20
    .line 21
    invoke-static {p1, p2}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    sget-object p2, Lrea;->b:Lwrg;

    .line 26
    .line 27
    invoke-direct {p0, p1, p2}, Laalq;->x(Ljava/util/List;Lwrg;)V

    .line 28
    .line 29
    .line 30
    return-void
.end method

.method public final o(Ljava/util/Collection;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    new-array v0, v0, [Lrea;

    .line 3
    .line 4
    invoke-interface {p1, v0}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    check-cast p1, [Lrea;

    .line 9
    .line 10
    invoke-static {p1}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    sget-object v0, Lrea;->b:Lwrg;

    .line 15
    .line 16
    invoke-direct {p0, p1, v0}, Laalq;->x(Ljava/util/List;Lwrg;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public final p()Lktk;
    .locals 7

    .line 1
    iget-object v0, p0, Laalq;->d:Ljava/lang/Object;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lkqk;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lxhd;

    .line 12
    .line 13
    const/16 v1, 0x1ca

    .line 14
    .line 15
    const-string v2, "ParallelBatchRecognizer.java"

    .line 16
    .line 17
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/ParallelBatchRecognizer$PathTracker"

    .line 18
    .line 19
    const-string v4, "toPath"

    .line 20
    .line 21
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    check-cast v0, Lxhd;

    .line 26
    .line 27
    const-string v1, "A path was still running when the report was built."

    .line 28
    .line 29
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    sget-object v0, Lktl;->g:Lktl;

    .line 33
    .line 34
    :cond_0
    new-instance v1, Lktk;

    .line 35
    .line 36
    iget-object v2, p0, Laalq;->c:Ljava/lang/Object;

    .line 37
    .line 38
    iget-object v3, p0, Laalq;->e:Ljava/lang/Object;

    .line 39
    .line 40
    iget-object v4, p0, Laalq;->a:Ljava/lang/Object;

    .line 41
    .line 42
    iget-object p0, p0, Laalq;->b:Ljava/lang/Object;

    .line 43
    .line 44
    move-object v6, p0

    .line 45
    check-cast v6, Lkte;

    .line 46
    .line 47
    move-object v5, v4

    .line 48
    check-cast v5, Lj$/time/Duration;

    .line 49
    .line 50
    move-object v4, v3

    .line 51
    check-cast v4, Lj$/time/Duration;

    .line 52
    .line 53
    move-object v3, v2

    .line 54
    check-cast v3, Lktj;

    .line 55
    .line 56
    move-object v2, v0

    .line 57
    check-cast v2, Lktl;

    .line 58
    .line 59
    invoke-direct/range {v1 .. v6}, Lktk;-><init>(Lktl;Lktj;Lj$/time/Duration;Lj$/time/Duration;Lkte;)V

    .line 60
    .line 61
    .line 62
    return-object v1
.end method

.method public final q(Lktl;Lj$/time/Duration;)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Laalq;->u()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-virtual {p0, p1, v0, p2}, Laalq;->r(Lktl;Lkte;Lj$/time/Duration;)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final r(Lktl;Lkte;Lj$/time/Duration;)V
    .locals 0

    .line 1
    iput-object p1, p0, Laalq;->d:Ljava/lang/Object;

    .line 2
    .line 3
    iput-object p2, p0, Laalq;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p3, p0, Laalq;->a:Ljava/lang/Object;

    .line 6
    .line 7
    return-void
.end method

.method public final s(Lktj;)V
    .locals 1

    .line 1
    sget-object v0, Lktl;->a:Lktl;

    .line 2
    .line 3
    iput-object v0, p0, Laalq;->d:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p1, p0, Laalq;->c:Ljava/lang/Object;

    .line 6
    .line 7
    return-void
.end method

.method public final t()Z
    .locals 0

    .line 1
    iget-object p0, p0, Laalq;->e:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final u()Z
    .locals 0

    .line 1
    iget-object p0, p0, Laalq;->d:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final v()Lgrj;
    .locals 8

    .line 1
    iget-object v0, p0, Laalq;->c:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Laalq;->b:Ljava/lang/Object;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    new-instance v2, Lgrj;

    .line 10
    .line 11
    iget-object v3, p0, Laalq;->a:Ljava/lang/Object;

    .line 12
    .line 13
    iget-object v4, p0, Laalq;->e:Ljava/lang/Object;

    .line 14
    .line 15
    iget-object p0, p0, Laalq;->d:Ljava/lang/Object;

    .line 16
    .line 17
    move-object v6, p0

    .line 18
    check-cast v6, Lgrf;

    .line 19
    .line 20
    move-object v5, v4

    .line 21
    check-cast v5, Lgri;

    .line 22
    .line 23
    move-object v4, v3

    .line 24
    check-cast v4, Lgrh;

    .line 25
    .line 26
    move-object v7, v1

    .line 27
    check-cast v7, Lgrc;

    .line 28
    .line 29
    move-object v3, v0

    .line 30
    check-cast v3, Lgrd;

    .line 31
    .line 32
    invoke-direct/range {v2 .. v7}, Lgrj;-><init>(Lgrd;Lgrh;Lgri;Lgrf;Lgrc;)V

    .line 33
    .line 34
    .line 35
    return-object v2

    .line 36
    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;

    .line 37
    .line 38
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 39
    .line 40
    .line 41
    iget-object v1, p0, Laalq;->c:Ljava/lang/Object;

    .line 42
    .line 43
    if-nez v1, :cond_1

    .line 44
    .line 45
    const-string v1, " contentType"

    .line 46
    .line 47
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 48
    .line 49
    .line 50
    :cond_1
    iget-object p0, p0, Laalq;->b:Ljava/lang/Object;

    .line 51
    .line 52
    if-nez p0, :cond_2

    .line 53
    .line 54
    const-string p0, " callbackInfo"

    .line 55
    .line 56
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 57
    .line 58
    .line 59
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 60
    .line 61
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    const-string v1, "Missing required properties:"

    .line 66
    .line 67
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    throw p0
.end method

.method public final varargs w([Laalq;)V
    .locals 2

    .line 1
    invoke-static {p1}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Lqbv;

    .line 6
    .line 7
    const/4 v1, 0x5

    .line 8
    invoke-direct {v0, v1}, Lqbv;-><init>(I)V

    .line 9
    .line 10
    .line 11
    invoke-static {p1, v0}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    sget-object v0, Lrea;->a:Lwrg;

    .line 16
    .line 17
    invoke-direct {p0, p1, v0}, Laalq;->x(Ljava/util/List;Lwrg;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method
