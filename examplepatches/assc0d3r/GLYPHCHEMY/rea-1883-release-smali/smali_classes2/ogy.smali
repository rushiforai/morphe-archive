.class public final Logy;
.super Lohg;
.source "PG"


# static fields
.field public static final a:I = 0x1ada1


# instance fields
.field public final b:I

.field final c:I

.field public final d:Ljava/lang/String;

.field final e:Lwyx;

.field public final f:Z


# direct methods
.method static constructor <clinit>()V
    .locals 0

    .line 1
    return-void
.end method

.method public constructor <init>(IILjava/lang/String;Lwyx;Z)V
    .locals 2

    .line 1
    sget v0, Logy;->a:I

    .line 2
    .line 3
    invoke-static {v0, p1, p2}, Logy;->c(III)J

    .line 4
    .line 5
    .line 6
    move-result-wide v0

    .line 7
    invoke-direct {p0, v0, v1}, Lohg;-><init>(J)V

    .line 8
    .line 9
    .line 10
    iput p1, p0, Logy;->b:I

    .line 11
    .line 12
    iput p2, p0, Logy;->c:I

    .line 13
    .line 14
    iput-object p3, p0, Logy;->d:Ljava/lang/String;

    .line 15
    .line 16
    iput-object p4, p0, Logy;->e:Lwyx;

    .line 17
    .line 18
    iput-boolean p5, p0, Logy;->f:Z

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    sget p0, Logy;->a:I

    .line 2
    .line 3
    return p0
.end method

.method public final b(Ljava/lang/CharSequence;)Z
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_1

    .line 3
    .line 4
    iget-object v1, p0, Logy;->d:Ljava/lang/String;

    .line 5
    .line 6
    invoke-virtual {v1, p1}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    const/4 v2, 0x1

    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Logy;->e:Lwyx;

    .line 14
    .line 15
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    new-instance v1, Lndx;

    .line 20
    .line 21
    const/4 v3, 0x7

    .line 22
    invoke-direct {v1, p1, v3}, Lndx;-><init>(Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    invoke-interface {p0, v1}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    if-eqz p0, :cond_1

    .line 30
    .line 31
    :cond_0
    move v0, v2

    .line 32
    :cond_1
    return v0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Logy;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    move-object v1, p1

    .line 10
    check-cast v1, Logy;

    .line 11
    .line 12
    invoke-super {p0, p1}, Lohg;->equals(Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    if-eqz p1, :cond_0

    .line 17
    .line 18
    iget p1, p0, Logy;->b:I

    .line 19
    .line 20
    iget v3, v1, Logy;->b:I

    .line 21
    .line 22
    if-ne p1, v3, :cond_0

    .line 23
    .line 24
    iget p1, p0, Logy;->c:I

    .line 25
    .line 26
    iget v3, v1, Logy;->c:I

    .line 27
    .line 28
    if-ne p1, v3, :cond_0

    .line 29
    .line 30
    iget-object p1, p0, Logy;->d:Ljava/lang/String;

    .line 31
    .line 32
    iget-object v3, v1, Logy;->d:Ljava/lang/String;

    .line 33
    .line 34
    invoke-virtual {p1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result p1

    .line 38
    if-eqz p1, :cond_0

    .line 39
    .line 40
    iget-object p1, p0, Logy;->e:Lwyx;

    .line 41
    .line 42
    iget-object v3, v1, Logy;->e:Lwyx;

    .line 43
    .line 44
    invoke-static {p1, v3}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    move-result p1

    .line 48
    if-eqz p1, :cond_0

    .line 49
    .line 50
    iget-boolean p0, p0, Logy;->f:Z

    .line 51
    .line 52
    iget-boolean p1, v1, Logy;->f:Z

    .line 53
    .line 54
    if-eq p0, p1, :cond_1

    .line 55
    .line 56
    :cond_0
    move v0, v2

    .line 57
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 4

    .line 1
    invoke-super {p0}, Lohg;->hashCode()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    const/4 v1, 0x6

    .line 10
    new-array v1, v1, [Ljava/lang/Object;

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    aput-object v0, v1, v2

    .line 14
    .line 15
    iget v0, p0, Logy;->b:I

    .line 16
    .line 17
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    const/4 v2, 0x1

    .line 22
    aput-object v0, v1, v2

    .line 23
    .line 24
    iget v0, p0, Logy;->c:I

    .line 25
    .line 26
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    const/4 v2, 0x2

    .line 31
    aput-object v0, v1, v2

    .line 32
    .line 33
    iget-object v0, p0, Logy;->d:Ljava/lang/String;

    .line 34
    .line 35
    iget-object v2, p0, Logy;->e:Lwyx;

    .line 36
    .line 37
    invoke-virtual {v2}, Lwyx;->hashCode()I

    .line 38
    .line 39
    .line 40
    move-result v2

    .line 41
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    const/4 v3, 0x4

    .line 46
    aput-object v2, v1, v3

    .line 47
    .line 48
    iget-boolean p0, p0, Logy;->f:Z

    .line 49
    .line 50
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    const/4 v2, 0x3

    .line 55
    aput-object v0, v1, v2

    .line 56
    .line 57
    const/4 v0, 0x5

    .line 58
    aput-object p0, v1, v0

    .line 59
    .line 60
    invoke-static {v1}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 61
    .line 62
    .line 63
    move-result p0

    .line 64
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 4

    .line 1
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "id"

    .line 6
    .line 7
    iget-wide v2, p0, Logy;->g:J

    .line 8
    .line 9
    invoke-virtual {v0, v1, v2, v3}, Lwrj;->g(Ljava/lang/String;J)V

    .line 10
    .line 11
    .line 12
    const-string v1, "categoryIndex"

    .line 13
    .line 14
    iget v2, p0, Logy;->b:I

    .line 15
    .line 16
    invoke-virtual {v0, v1, v2}, Lwrj;->f(Ljava/lang/String;I)V

    .line 17
    .line 18
    .line 19
    const-string v1, "idInCategory"

    .line 20
    .line 21
    iget v2, p0, Logy;->c:I

    .line 22
    .line 23
    invoke-virtual {v0, v1, v2}, Lwrj;->f(Ljava/lang/String;I)V

    .line 24
    .line 25
    .line 26
    const-string v1, "primary"

    .line 27
    .line 28
    iget-object v2, p0, Logy;->d:Ljava/lang/String;

    .line 29
    .line 30
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    const-string v1, "secondaries"

    .line 34
    .line 35
    iget-object v2, p0, Logy;->e:Lwyx;

    .line 36
    .line 37
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    const-string v1, "useStickyVariant"

    .line 41
    .line 42
    iget-boolean p0, p0, Logy;->f:Z

    .line 43
    .line 44
    invoke-virtual {v0, v1, p0}, Lwrj;->h(Ljava/lang/String;Z)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    return-object p0
.end method
