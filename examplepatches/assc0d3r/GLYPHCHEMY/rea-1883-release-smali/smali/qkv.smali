.class public final Lqkv;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final g:Lxhg;


# instance fields
.field public final a:Ljava/lang/Class;

.field public final b:Ljava/lang/Class;

.field public final c:Lqku;

.field public final d:Lwyx;

.field public final e:Lqkq;

.field public final f:I

.field private final h:Lwze;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/module/ModuleDef"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqkv;->g:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqkt;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget v0, p1, Lqkt;->g:I

    .line 5
    .line 6
    iput v0, p0, Lqkv;->f:I

    .line 7
    .line 8
    iget-object v0, p1, Lqkt;->a:Ljava/lang/Class;

    .line 9
    .line 10
    iput-object v0, p0, Lqkv;->a:Ljava/lang/Class;

    .line 11
    .line 12
    iget-object v0, p1, Lqkt;->b:Ljava/lang/Class;

    .line 13
    .line 14
    iput-object v0, p0, Lqkv;->b:Ljava/lang/Class;

    .line 15
    .line 16
    iget-object v0, p1, Lqkt;->c:Lqku;

    .line 17
    .line 18
    iput-object v0, p0, Lqkv;->c:Lqku;

    .line 19
    .line 20
    iget-object v0, p1, Lqkt;->d:Lwys;

    .line 21
    .line 22
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    iput-object v0, p0, Lqkv;->d:Lwyx;

    .line 27
    .line 28
    iget-object v0, p1, Lqkt;->f:Lqkn;

    .line 29
    .line 30
    if-eqz v0, :cond_0

    .line 31
    .line 32
    new-instance v1, Lqkq;

    .line 33
    .line 34
    invoke-direct {v1, v0}, Lqkq;-><init>(Lqkn;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    const/4 v1, 0x0

    .line 39
    :goto_0
    iput-object v1, p0, Lqkv;->e:Lqkq;

    .line 40
    .line 41
    iget-object p1, p1, Lqkt;->e:Lwza;

    .line 42
    .line 43
    const/4 v0, 0x1

    .line 44
    invoke-virtual {p1, v0}, Lwza;->f(Z)Lwze;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    iput-object p1, p0, Lqkv;->h:Lwze;

    .line 49
    .line 50
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget-object p0, p0, Lqkv;->e:Lqkq;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget p0, p0, Lqkq;->h:I

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const p0, 0x7fffffff

    .line 9
    .line 10
    .line 11
    :goto_0
    return p0
.end method

.method public final b()I
    .locals 0

    .line 1
    iget-object p0, p0, Lqkv;->e:Lqkq;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget p0, p0, Lqkq;->g:I

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return p0
.end method

.method public final c()Lwyx;
    .locals 0

    .line 1
    iget-object p0, p0, Lqkv;->e:Lqkq;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lqkq;->j:Lwyx;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    sget-object p0, Lxed;->a:Lwyx;

    .line 9
    .line 10
    :goto_0
    return-object p0
.end method

.method public final d()Lwyx;
    .locals 5

    .line 1
    iget-object p0, p0, Lqkv;->e:Lqkq;

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    new-instance v0, Lwys;

    .line 6
    .line 7
    const/4 v1, 0x4

    .line 8
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lqkq;->l:Lwyx;

    .line 12
    .line 13
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    const/4 v2, 0x0

    .line 18
    :goto_0
    if-ge v2, v1, :cond_0

    .line 19
    .line 20
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    check-cast v3, Lqkp;

    .line 25
    .line 26
    new-instance v4, Lqko;

    .line 27
    .line 28
    invoke-direct {v4, v3}, Lqko;-><init>(Lqkp;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v0, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    add-int/lit8 v2, v2, 0x1

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    goto :goto_1

    .line 42
    :cond_1
    sget-object p0, Lxed;->a:Lwyx;

    .line 43
    .line 44
    :goto_1
    return-object p0
.end method

.method public final e()Lwyx;
    .locals 5

    .line 1
    iget-object p0, p0, Lqkv;->e:Lqkq;

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    new-instance v0, Lwys;

    .line 6
    .line 7
    const/4 v1, 0x4

    .line 8
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lqkq;->k:Lwyx;

    .line 12
    .line 13
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    const/4 v2, 0x0

    .line 18
    :goto_0
    if-ge v2, v1, :cond_0

    .line 19
    .line 20
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    check-cast v3, Lqkp;

    .line 25
    .line 26
    new-instance v4, Lqko;

    .line 27
    .line 28
    invoke-direct {v4, v3}, Lqko;-><init>(Lqkp;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v0, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    add-int/lit8 v2, v2, 0x1

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    goto :goto_1

    .line 42
    :cond_1
    sget-object p0, Lxed;->a:Lwyx;

    .line 43
    .line 44
    :goto_1
    return-object p0
.end method

.method public final f()Lwze;
    .locals 0

    .line 1
    iget-object p0, p0, Lqkv;->e:Lqkq;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lqkq;->f:Lwze;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    sget-object p0, Lxei;->b:Lwze;

    .line 9
    .line 10
    :goto_0
    return-object p0
.end method

.method public final g()Lwze;
    .locals 0

    .line 1
    iget-object p0, p0, Lqkv;->e:Lqkq;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lqkq;->e:Lwze;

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

.method public getModuleIdInt()I
    .locals 0

    .line 1
    iget p0, p0, Lqkv;->f:I

    .line 2
    .line 3
    add-int/lit8 p0, p0, -0x1

    .line 4
    .line 5
    return p0
.end method

.method public final h()Ljava/util/List;
    .locals 0

    .line 1
    iget-object p0, p0, Lqkv;->e:Lqkq;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lqkq;->n:Lwyx;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    sget-object p0, Lxed;->a:Lwyx;

    .line 9
    .line 10
    :goto_0
    return-object p0
.end method

.method public final i(Lqzm;)Z
    .locals 3

    .line 1
    iget-object p0, p0, Lqkv;->e:Lqkq;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eqz p0, :cond_1

    .line 5
    .line 6
    iget-object p0, p0, Lqkq;->e:Lwze;

    .line 7
    .line 8
    invoke-virtual {p0}, Lwze;->js()Lxaf;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-virtual {p0}, Lxaf;->k()Lxfo;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-eqz v1, :cond_1

    .line 21
    .line 22
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    check-cast v1, Ljava/util/Map$Entry;

    .line 27
    .line 28
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    invoke-static {v2}, Lk$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Ljava/util/function/BiPredicate;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    check-cast v1, Ljava/lang/String;

    .line 41
    .line 42
    invoke-static {v2, p1, v1}, Lk$$ExternalSyntheticApiModelOutline0;->m(Ljava/util/function/BiPredicate;Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    if-nez v1, :cond_0

    .line 47
    .line 48
    const/4 v0, 0x0

    .line 49
    goto :goto_1

    .line 50
    :cond_0
    goto :goto_0

    .line 51
    :cond_1
    :goto_1
    return v0
.end method

.method public final j()Z
    .locals 2

    .line 1
    invoke-virtual {p0}, Lqkv;->f()Lwze;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Lwze;->js()Lxaf;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    new-instance v0, Lncd;

    .line 14
    .line 15
    const/16 v1, 0xd

    .line 16
    .line 17
    invoke-direct {v0, v1}, Lncd;-><init>(I)V

    .line 18
    .line 19
    .line 20
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->allMatch(Ljava/util/function/Predicate;)Z

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    return p0
.end method

.method public final k(Landroid/content/Context;)Z
    .locals 1

    .line 1
    iget-object p0, p0, Lqkv;->e:Lqkq;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lqkq;->q:Ljava/util/function/Predicate;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    invoke-static {p1}, Lslh;->b(Landroid/content/Context;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz p0, :cond_1

    .line 14
    .line 15
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Predicate;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    :cond_1
    return v0
.end method

.method public final l(Lmsa;)Z
    .locals 1

    .line 1
    iget-object p0, p0, Lqkv;->e:Lqkq;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eqz p0, :cond_0

    .line 5
    .line 6
    iget-object p0, p0, Lqkq;->p:Ljava/util/function/Predicate;

    .line 7
    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Predicate;Ljava/lang/Object;)Z

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    if-nez p0, :cond_0

    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    :cond_0
    return v0
.end method

.method public final m(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    :try_start_0
    iget-object v1, p0, Lqkv;->h:Lwze;

    .line 3
    .line 4
    invoke-virtual {v1, p1, v0}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    invoke-virtual {p2, v1}, Ljava/lang/Class;->cast(Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/ClassCastException; {:try_start_0 .. :try_end_0} :catch_0

    .line 12
    goto :goto_0

    .line 13
    :catch_0
    move-exception v1

    .line 14
    sget-object v2, Lqkv;->g:Lxhg;

    .line 15
    .line 16
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    check-cast v2, Lxhd;

    .line 21
    .line 22
    invoke-interface {v2, v1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    check-cast v1, Lxhd;

    .line 27
    .line 28
    const/16 v2, 0x7f

    .line 29
    .line 30
    const-string v3, "ModuleDef.java"

    .line 31
    .line 32
    const-string v4, "com/google/android/libraries/inputmethod/module/ModuleDef"

    .line 33
    .line 34
    const-string v5, "getPayload"

    .line 35
    .line 36
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    check-cast v1, Lxhd;

    .line 41
    .line 42
    iget-object p0, p0, Lqkv;->h:Lwze;

    .line 43
    .line 44
    invoke-virtual {p0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    const-string p1, "Cannot cast %s to %s"

    .line 49
    .line 50
    invoke-interface {v1, p1, p0, p2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    :goto_0
    return-object v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Lqkv;->a:Ljava/lang/Class;

    .line 6
    .line 7
    const-string v2, "interface"

    .line 8
    .line 9
    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    iget-object v1, p0, Lqkv;->b:Ljava/lang/Class;

    .line 17
    .line 18
    const-string v2, "class"

    .line 19
    .line 20
    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    const-string v1, "strategy"

    .line 28
    .line 29
    iget-object p0, p0, Lqkv;->c:Lqku;

    .line 30
    .line 31
    invoke-virtual {v0, v1, p0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    return-object p0
.end method
