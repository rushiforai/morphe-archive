.class public final Lcsr;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lcsr;


# instance fields
.field public final b:Lcsn;

.field public final c:Lcsq;

.field public final d:Lcsq;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lcsr;

    .line 2
    .line 3
    sget-object v1, Lcsn;->b:Lcsn;

    .line 4
    .line 5
    sget-object v2, Lcsq;->b:Lcsq;

    .line 6
    .line 7
    invoke-direct {v0, v1, v2, v2}, Lcsr;-><init>(Lcsn;Lcsq;Lcsq;)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Lcsr;->a:Lcsr;

    .line 11
    .line 12
    new-instance v0, Lcsr;

    .line 13
    .line 14
    sget-object v1, Lcsn;->b:Lcsn;

    .line 15
    .line 16
    sget-object v2, Lcsq;->b:Lcsq;

    .line 17
    .line 18
    sget-object v3, Lcsq;->c:Lcsq;

    .line 19
    .line 20
    invoke-direct {v0, v1, v2, v3}, Lcsr;-><init>(Lcsn;Lcsq;Lcsq;)V

    .line 21
    .line 22
    .line 23
    new-instance v0, Lcsr;

    .line 24
    .line 25
    sget-object v1, Lcsn;->a:Lcsn;

    .line 26
    .line 27
    sget-object v2, Lcsq;->c:Lcsq;

    .line 28
    .line 29
    sget-object v3, Lcsq;->b:Lcsq;

    .line 30
    .line 31
    invoke-direct {v0, v1, v2, v3}, Lcsr;-><init>(Lcsn;Lcsq;Lcsq;)V

    .line 32
    .line 33
    .line 34
    new-instance v0, Lcsr;

    .line 35
    .line 36
    sget-object v1, Lcsn;->d:Lcsn;

    .line 37
    .line 38
    sget-object v2, Lcsq;->b:Lcsq;

    .line 39
    .line 40
    sget-object v3, Lcsq;->c:Lcsq;

    .line 41
    .line 42
    invoke-direct {v0, v1, v2, v3}, Lcsr;-><init>(Lcsn;Lcsq;Lcsq;)V

    .line 43
    .line 44
    .line 45
    new-instance v0, Lcsr;

    .line 46
    .line 47
    sget-object v1, Lcsn;->c:Lcsn;

    .line 48
    .line 49
    sget-object v2, Lcsq;->c:Lcsq;

    .line 50
    .line 51
    sget-object v3, Lcsq;->b:Lcsq;

    .line 52
    .line 53
    invoke-direct {v0, v1, v2, v3}, Lcsr;-><init>(Lcsn;Lcsq;Lcsq;)V

    .line 54
    .line 55
    .line 56
    return-void
.end method

.method public constructor <init>(Lcsn;Lcsq;Lcsq;)V
    .locals 1

    .line 1
    const-string v0, "alignment"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "width"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "height"

    .line 12
    .line 13
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object p1, p0, Lcsr;->b:Lcsn;

    .line 20
    .line 21
    iput-object p2, p0, Lcsr;->c:Lcsq;

    .line 22
    .line 23
    iput-object p3, p0, Lcsr;->d:Lcsq;

    .line 24
    .line 25
    return-void
.end method

.method public static final c(Lcty;)Lcts;
    .locals 3

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lcty;->a:Ljava/util/List;

    .line 7
    .line 8
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eqz v1, :cond_1

    .line 17
    .line 18
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    instance-of v2, v1, Lcts;

    .line 23
    .line 24
    if-eqz v2, :cond_0

    .line 25
    .line 26
    invoke-interface {v0, v1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    :cond_0
    goto :goto_0

    .line 30
    :cond_1
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    const/4 v1, 0x1

    .line 35
    if-ne p0, v1, :cond_2

    .line 36
    .line 37
    const/4 p0, 0x0

    .line 38
    invoke-interface {v0, p0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    check-cast p0, Lcts;

    .line 43
    .line 44
    goto :goto_1

    .line 45
    :cond_2
    const/4 p0, 0x0

    .line 46
    :goto_1
    return-object p0
.end method


# virtual methods
.method public final a(Lcty;)Z
    .locals 3

    .line 1
    iget-object v0, p0, Lcsr;->d:Lcsq;

    .line 2
    .line 3
    sget-object v1, Lcsq;->c:Lcsq;

    .line 4
    .line 5
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v1, 0x0

    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    invoke-static {p1}, Lcsr;->c(Lcty;)Lcts;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    const/4 v0, 0x1

    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    invoke-virtual {p1}, Lcts;->b()Lctp;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    sget-object v2, Lctp;->b:Lctp;

    .line 24
    .line 25
    invoke-static {p1, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result p1

    .line 29
    if-eqz p1, :cond_0

    .line 30
    .line 31
    const/4 p1, 0x2

    .line 32
    new-array p1, p1, [Lcsn;

    .line 33
    .line 34
    sget-object v2, Lcsn;->a:Lcsn;

    .line 35
    .line 36
    aput-object v2, p1, v1

    .line 37
    .line 38
    sget-object v2, Lcsn;->c:Lcsn;

    .line 39
    .line 40
    aput-object v2, p1, v0

    .line 41
    .line 42
    invoke-static {p1}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    iget-object p0, p0, Lcsr;->b:Lcsn;

    .line 47
    .line 48
    invoke-interface {p1, p0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    move-result p0

    .line 52
    if-eqz p0, :cond_1

    .line 53
    .line 54
    :cond_0
    move v1, v0

    .line 55
    :cond_1
    return v1
.end method

.method public final b(Lcty;)Z
    .locals 3

    .line 1
    iget-object v0, p0, Lcsr;->c:Lcsq;

    .line 2
    .line 3
    sget-object v1, Lcsq;->c:Lcsq;

    .line 4
    .line 5
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v1, 0x0

    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    invoke-static {p1}, Lcsr;->c(Lcty;)Lcts;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    const/4 v0, 0x1

    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    invoke-virtual {p1}, Lcts;->b()Lctp;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    sget-object v2, Lctp;->a:Lctp;

    .line 24
    .line 25
    invoke-static {p1, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result p1

    .line 29
    if-eqz p1, :cond_0

    .line 30
    .line 31
    const/4 p1, 0x2

    .line 32
    new-array p1, p1, [Lcsn;

    .line 33
    .line 34
    sget-object v2, Lcsn;->b:Lcsn;

    .line 35
    .line 36
    aput-object v2, p1, v1

    .line 37
    .line 38
    sget-object v2, Lcsn;->d:Lcsn;

    .line 39
    .line 40
    aput-object v2, p1, v0

    .line 41
    .line 42
    invoke-static {p1}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    iget-object p0, p0, Lcsr;->b:Lcsn;

    .line 47
    .line 48
    invoke-interface {p1, p0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    move-result p0

    .line 52
    if-eqz p0, :cond_1

    .line 53
    .line 54
    :cond_0
    move v1, v0

    .line 55
    :cond_1
    return v1
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lcsr;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Lcsr;->b:Lcsn;

    .line 10
    .line 11
    check-cast p1, Lcsr;

    .line 12
    .line 13
    iget-object v3, p1, Lcsr;->b:Lcsn;

    .line 14
    .line 15
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    iget-object v1, p0, Lcsr;->c:Lcsq;

    .line 22
    .line 23
    iget-object v3, p1, Lcsr;->c:Lcsq;

    .line 24
    .line 25
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-eqz v1, :cond_0

    .line 30
    .line 31
    iget-object p0, p0, Lcsr;->d:Lcsq;

    .line 32
    .line 33
    iget-object p1, p1, Lcsr;->d:Lcsq;

    .line 34
    .line 35
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result p0

    .line 39
    if-nez p0, :cond_1

    .line 40
    .line 41
    :cond_0
    move v0, v2

    .line 42
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget-object v0, p0, Lcsr;->b:Lcsn;

    .line 2
    .line 3
    iget v0, v0, Lcsn;->e:I

    .line 4
    .line 5
    mul-int/lit8 v0, v0, 0x1f

    .line 6
    .line 7
    iget-object v1, p0, Lcsr;->c:Lcsq;

    .line 8
    .line 9
    invoke-virtual {v1}, Lcsq;->hashCode()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    add-int/2addr v0, v1

    .line 14
    iget-object p0, p0, Lcsr;->d:Lcsq;

    .line 15
    .line 16
    mul-int/lit8 v0, v0, 0x1f

    .line 17
    .line 18
    invoke-virtual {p0}, Lcsq;->hashCode()I

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    add-int/2addr v0, p0

    .line 23
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "Bounds:{alignment="

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lcsr;->b:Lcsn;

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    const-string v1, ", width="

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    iget-object v1, p0, Lcsr;->c:Lcsq;

    .line 19
    .line 20
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    const-string v1, ", height="

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Lcsr;->d:Lcsq;

    .line 29
    .line 30
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    const/16 p0, 0x7d

    .line 34
    .line 35
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    return-object p0
.end method
