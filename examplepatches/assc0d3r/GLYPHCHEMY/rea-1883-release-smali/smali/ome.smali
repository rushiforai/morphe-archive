.class final Lome;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lomy;


# instance fields
.field private final a:Ljava/lang/String;

.field private final b:Ljava/lang/Object;

.field private final c:Ljava/lang/Class;


# direct methods
.method public constructor <init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lome;->a:Ljava/lang/String;

    .line 5
    .line 6
    iput-object p3, p0, Lome;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lome;->c:Ljava/lang/Class;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final b()Lonq;
    .locals 4

    .line 1
    sget-object v0, Lonu;->a:Lonu;

    .line 2
    .line 3
    iget-object v0, p0, Lome;->b:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-static {v0}, Lonu;->a(Ljava/lang/Object;)Lonr;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    sget-object p0, Lonq;->a:Lonq;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    sget-object v1, Lonq;->a:Lonq;

    .line 15
    .line 16
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    iget-object p0, p0, Lome;->a:Ljava/lang/String;

    .line 21
    .line 22
    invoke-virtual {v1}, Laawz;->O()V

    .line 23
    .line 24
    .line 25
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 26
    .line 27
    check-cast v2, Lonq;

    .line 28
    .line 29
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    iget v3, v2, Lonq;->b:I

    .line 33
    .line 34
    or-int/lit8 v3, v3, 0x1

    .line 35
    .line 36
    iput v3, v2, Lonq;->b:I

    .line 37
    .line 38
    iput-object p0, v2, Lonq;->c:Ljava/lang/String;

    .line 39
    .line 40
    sget-object p0, Lonp;->a:Lonp;

    .line 41
    .line 42
    iget p0, p0, Lonp;->h:I

    .line 43
    .line 44
    invoke-virtual {v1, p0, v0}, Laawz;->ay(ILonr;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {v1}, Laawz;->O()V

    .line 48
    .line 49
    .line 50
    iget-object p0, v1, Laawz;->b:Laaxe;

    .line 51
    .line 52
    check-cast p0, Lonq;

    .line 53
    .line 54
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    iput-object v0, p0, Lonq;->d:Lonr;

    .line 58
    .line 59
    iget v0, p0, Lonq;->b:I

    .line 60
    .line 61
    or-int/lit8 v0, v0, 0x2

    .line 62
    .line 63
    iput v0, p0, Lonq;->b:I

    .line 64
    .line 65
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    check-cast p0, Lonq;

    .line 70
    .line 71
    :goto_0
    return-object p0
.end method

.method public final c()Ljava/lang/Class;
    .locals 0

    .line 1
    iget-object p0, p0, Lome;->c:Ljava/lang/Class;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lome;->b:Ljava/lang/Object;

    .line 2
    .line 3
    return-object p0
.end method

.method public final e()Ljava/lang/Object;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final f(Lonp;Z)Ljava/lang/Object;
    .locals 0

    .line 1
    sget-object p2, Lonp;->a:Lonp;

    .line 2
    .line 3
    if-ne p1, p2, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lome;->b:Ljava/lang/Object;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return-object p0
.end method

.method public final g()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lome;->b:Ljava/lang/Object;

    .line 2
    .line 3
    return-object p0
.end method

.method public final h()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lome;->a:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final i(Lomf;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final j(Lomf;Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final k(Lomf;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final l(Lonp;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final m()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final n(Ljava/lang/Object;Z)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final o(Lonp;Z)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final p(Lonp;Ljava/lang/Object;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final q(Lonp;Ljava/lang/Object;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final r()V
    .locals 0

    .line 1
    return-void
.end method

.method public final s(Ljava/lang/Object;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Lome;->b:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-static {v0}, Lomn;->t(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lwrj;

    .line 8
    .line 9
    iget-object v2, p0, Lome;->a:Ljava/lang/String;

    .line 10
    .line 11
    invoke-direct {v1, v2}, Lwrj;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lome;->c:Ljava/lang/Class;

    .line 15
    .line 16
    const-string v2, "type"

    .line 17
    .line 18
    invoke-virtual {p0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-virtual {v1, v2, p0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    const-string p0, "finalValue"

    .line 26
    .line 27
    invoke-virtual {v1, p0, v0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    sget-object p0, Lonp;->a:Lonp;

    .line 31
    .line 32
    invoke-virtual {p0}, Lonp;->name()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-virtual {v1, p0, v0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v1}, Lwrj;->toString()Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    return-object p0
.end method
