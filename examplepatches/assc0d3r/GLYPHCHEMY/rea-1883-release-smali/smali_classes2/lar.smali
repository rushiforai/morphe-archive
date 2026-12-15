.class public final Llar;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Ljava/lang/Object;

.field private b:Z

.field private c:B

.field private d:Ljava/lang/Object;


# direct methods
.method public constructor <init>([B[B)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object p1, Lwpr;->a:Lwpr;

    .line 5
    .line 6
    iput-object p1, p0, Llar;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Llat;
    .locals 2

    .line 1
    iget-object v0, p0, Llar;->d:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast v0, Lxad;

    .line 6
    .line 7
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iput-object v0, p0, Llar;->a:Ljava/lang/Object;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget-object v0, p0, Llar;->a:Ljava/lang/Object;

    .line 15
    .line 16
    if-nez v0, :cond_1

    .line 17
    .line 18
    sget-object v0, Lxej;->a:Lxej;

    .line 19
    .line 20
    iput-object v0, p0, Llar;->a:Ljava/lang/Object;

    .line 21
    .line 22
    :cond_1
    :goto_0
    iget-byte v0, p0, Llar;->c:B

    .line 23
    .line 24
    const/4 v1, 0x1

    .line 25
    if-ne v0, v1, :cond_2

    .line 26
    .line 27
    new-instance v0, Llat;

    .line 28
    .line 29
    iget-boolean v1, p0, Llar;->b:Z

    .line 30
    .line 31
    iget-object p0, p0, Llar;->a:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast p0, Lxaf;

    .line 34
    .line 35
    invoke-direct {v0, v1, p0}, Llat;-><init>(ZLxaf;)V

    .line 36
    .line 37
    .line 38
    return-object v0

    .line 39
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 40
    .line 41
    const-string v0, "Missing required properties: requireUnmeteredNetwork"

    .line 42
    .line 43
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    throw p0
.end method

.method public final b(Llas;)V
    .locals 3

    .line 1
    iget-object v0, p0, Llar;->d:Ljava/lang/Object;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Llar;->a:Ljava/lang/Object;

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    new-instance v0, Lxad;

    .line 10
    .line 11
    invoke-direct {v0}, Lxad;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Llar;->d:Ljava/lang/Object;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    new-instance v0, Lxad;

    .line 18
    .line 19
    invoke-direct {v0}, Lxad;-><init>()V

    .line 20
    .line 21
    .line 22
    iput-object v0, p0, Llar;->d:Ljava/lang/Object;

    .line 23
    .line 24
    iget-object v1, p0, Llar;->a:Ljava/lang/Object;

    .line 25
    .line 26
    move-object v2, v0

    .line 27
    check-cast v2, Lxad;

    .line 28
    .line 29
    invoke-virtual {v0, v1}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 30
    .line 31
    .line 32
    const/4 v0, 0x0

    .line 33
    iput-object v0, p0, Llar;->a:Ljava/lang/Object;

    .line 34
    .line 35
    :cond_1
    :goto_0
    iget-object p0, p0, Llar;->d:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast p0, Lxad;

    .line 38
    .line 39
    invoke-virtual {p0, p1}, Lxad;->h(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    return-void
.end method

.method public final c(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Llar;->b:Z

    .line 2
    .line 3
    const/4 p1, 0x1

    .line 4
    iput-byte p1, p0, Llar;->c:B

    .line 5
    .line 6
    return-void
.end method

.method public final d(Ljava/util/Set;)V
    .locals 1

    .line 1
    iget-object v0, p0, Llar;->d:Ljava/lang/Object;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-static {p1}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    iput-object p1, p0, Llar;->a:Ljava/lang/Object;

    .line 10
    .line 11
    return-void

    .line 12
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 13
    .line 14
    const-string p1, "Cannot set requiredNetworkTypes after calling requiredNetworkTypesBuilder()"

    .line 15
    .line 16
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    throw p0
.end method

.method public final e()Ljqw;
    .locals 3

    .line 1
    iget-byte v0, p0, Llar;->c:B

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Llar;->d:Ljava/lang/Object;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    new-instance v1, Ljqw;

    .line 11
    .line 12
    iget-object v2, p0, Llar;->a:Ljava/lang/Object;

    .line 13
    .line 14
    iget-boolean p0, p0, Llar;->b:Z

    .line 15
    .line 16
    check-cast v2, Lwrk;

    .line 17
    .line 18
    check-cast v0, Lnvn;

    .line 19
    .line 20
    invoke-direct {v1, v0, v2, p0}, Ljqw;-><init>(Lnvn;Lwrk;Z)V

    .line 21
    .line 22
    .line 23
    return-object v1

    .line 24
    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;

    .line 25
    .line 26
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 27
    .line 28
    .line 29
    iget-object v1, p0, Llar;->d:Ljava/lang/Object;

    .line 30
    .line 31
    if-nez v1, :cond_1

    .line 32
    .line 33
    const-string v1, " emojiKitchenBrowseEntryPointContext"

    .line 34
    .line 35
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    :cond_1
    iget-byte p0, p0, Llar;->c:B

    .line 39
    .line 40
    if-nez p0, :cond_2

    .line 41
    .line 42
    const-string p0, " restoreToPreviousUiRequired"

    .line 43
    .line 44
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 45
    .line 46
    .line 47
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 48
    .line 49
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    const-string v1, "Missing required properties:"

    .line 54
    .line 55
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    throw p0
.end method

.method public final f(Lnvn;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Llar;->d:Ljava/lang/Object;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null emojiKitchenBrowseEntryPointContext"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final g(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Llar;->b:Z

    .line 2
    .line 3
    const/4 p1, 0x1

    .line 4
    iput-byte p1, p0, Llar;->c:B

    .line 5
    .line 6
    return-void
.end method
