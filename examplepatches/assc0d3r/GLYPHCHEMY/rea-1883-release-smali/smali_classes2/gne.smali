.class public final Lgne;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Ljava/lang/Object;

.field public b:Ljava/lang/Object;

.field public c:Ljava/lang/Object;

.field public d:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 30
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>([B)V
    .locals 0

    .line 27
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object p1, Lwpr;->a:Lwpr;

    iput-object p1, p0, Lgne;->b:Ljava/lang/Object;

    iput-object p1, p0, Lgne;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([B[B)V
    .locals 0

    .line 28
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object p1, Lwpr;->a:Lwpr;

    iput-object p1, p0, Lgne;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([C[B)V
    .locals 0

    .line 29
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>([S)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object p1, Lctl;->b:Lctl;

    .line 5
    .line 6
    iput-object p1, p0, Lgne;->a:Ljava/lang/Object;

    .line 7
    .line 8
    sget-object p1, Lctj;->a:Lctj;

    .line 9
    .line 10
    iput-object p1, p0, Lgne;->c:Ljava/lang/Object;

    .line 11
    .line 12
    sget-object p1, Lcsh;->a:Lcsh;

    .line 13
    .line 14
    sget-object v0, Lcsi;->a:Lcsi;

    .line 15
    .line 16
    invoke-static {p1, v0, v0, v0}, Lbop;->n(Lcsh;Lcsi;Lcsi;Lcsi;)Lcsj;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    iput-object p1, p0, Lgne;->b:Ljava/lang/Object;

    .line 21
    .line 22
    sget-object p1, Lcsd;->a:Lcsd;

    .line 23
    .line 24
    iput-object p1, p0, Lgne;->d:Ljava/lang/Object;

    .line 25
    .line 26
    return-void
.end method


# virtual methods
.method public final a()Lgnf;
    .locals 4

    .line 1
    iget-object v0, p0, Lgne;->a:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lgne;->d:Ljava/lang/Object;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    new-instance v2, Lgnf;

    .line 10
    .line 11
    iget-object v3, p0, Lgne;->b:Ljava/lang/Object;

    .line 12
    .line 13
    iget-object p0, p0, Lgne;->c:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Lwrk;

    .line 16
    .line 17
    check-cast v3, Lwrk;

    .line 18
    .line 19
    check-cast v1, Lqnt;

    .line 20
    .line 21
    check-cast v0, Ljava/lang/String;

    .line 22
    .line 23
    invoke-direct {v2, v0, v3, p0, v1}, Lgnf;-><init>(Ljava/lang/String;Lwrk;Lwrk;Lqnt;)V

    .line 24
    .line 25
    .line 26
    return-object v2

    .line 27
    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;

    .line 28
    .line 29
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 30
    .line 31
    .line 32
    iget-object v1, p0, Lgne;->a:Ljava/lang/Object;

    .line 33
    .line 34
    if-nez v1, :cond_1

    .line 35
    .line 36
    const-string v1, " query"

    .line 37
    .line 38
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 39
    .line 40
    .line 41
    :cond_1
    iget-object p0, p0, Lgne;->d:Ljava/lang/Object;

    .line 42
    .line 43
    if-nez p0, :cond_2

    .line 44
    .line 45
    const-string p0, " priority"

    .line 46
    .line 47
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 48
    .line 49
    .line 50
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 51
    .line 52
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    const-string v1, "Missing required properties:"

    .line 57
    .line 58
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    throw p0
.end method

.method public final b()V
    .locals 1

    .line 1
    const-string v0, "categories"

    .line 2
    .line 3
    invoke-static {v0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iput-object v0, p0, Lgne;->b:Ljava/lang/Object;

    .line 8
    .line 9
    return-void
.end method

.method public final c(Ljava/lang/String;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lgne;->a:Ljava/lang/Object;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null query"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final d()Lgjc;
    .locals 4

    .line 1
    iget-object v0, p0, Lgne;->d:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lgne;->a:Ljava/lang/Object;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-object v2, p0, Lgne;->c:Ljava/lang/Object;

    .line 10
    .line 11
    if-eqz v2, :cond_0

    .line 12
    .line 13
    new-instance v3, Lgjc;

    .line 14
    .line 15
    iget-object p0, p0, Lgne;->b:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p0, Lwrk;

    .line 18
    .line 19
    check-cast v2, Lgkh;

    .line 20
    .line 21
    check-cast v1, Lzdq;

    .line 22
    .line 23
    invoke-direct {v3, v0, v1, p0, v2}, Lgjc;-><init>(Lwqz;Lzdq;Lwrk;Lgkh;)V

    .line 24
    .line 25
    .line 26
    return-object v3

    .line 27
    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;

    .line 28
    .line 29
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 30
    .line 31
    .line 32
    iget-object v1, p0, Lgne;->d:Ljava/lang/Object;

    .line 33
    .line 34
    if-nez v1, :cond_1

    .line 35
    .line 36
    const-string v1, " cacheQueryFn"

    .line 37
    .line 38
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 39
    .line 40
    .line 41
    :cond_1
    iget-object v1, p0, Lgne;->a:Ljava/lang/Object;

    .line 42
    .line 43
    if-nez v1, :cond_2

    .line 44
    .line 45
    const-string v1, " supportedDecoderCandidateType"

    .line 46
    .line 47
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 48
    .line 49
    .line 50
    :cond_2
    iget-object p0, p0, Lgne;->c:Ljava/lang/Object;

    .line 51
    .line 52
    if-nez p0, :cond_3

    .line 53
    .line 54
    const-string p0, " supplierType"

    .line 55
    .line 56
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 57
    .line 58
    .line 59
    :cond_3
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

.method public final e(Lxri;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iput-object p1, p0, Lgne;->b:Ljava/lang/Object;

    .line 6
    .line 7
    return-void
.end method

.method public final f(Ljava/util/Map;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iput-object p1, p0, Lgne;->c:Ljava/lang/Object;

    .line 6
    .line 7
    return-void
.end method

.method public final g()Lctm;
    .locals 4

    .line 1
    new-instance v0, Lctm;

    .line 2
    .line 3
    iget-object v1, p0, Lgne;->a:Ljava/lang/Object;

    .line 4
    .line 5
    iget-object v2, p0, Lgne;->c:Ljava/lang/Object;

    .line 6
    .line 7
    iget-object v3, p0, Lgne;->b:Ljava/lang/Object;

    .line 8
    .line 9
    iget-object p0, p0, Lgne;->d:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Lcsd;

    .line 12
    .line 13
    check-cast v3, Lcsj;

    .line 14
    .line 15
    check-cast v2, Lctj;

    .line 16
    .line 17
    check-cast v1, Lctl;

    .line 18
    .line 19
    invoke-direct {v0, v1, v2, v3, p0}, Lctm;-><init>(Lctl;Lctj;Lcsj;Lcsd;)V

    .line 20
    .line 21
    .line 22
    return-object v0
.end method

.method public final h(Lctl;)V
    .locals 1

    .line 1
    const-string v0, "type"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgne;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method
