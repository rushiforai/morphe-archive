.class public final Lkcg;
.super Ldz;
.source "PG"


# instance fields
.field private final a:Lwyx;

.field private final b:Lwyx;


# direct methods
.method public constructor <init>(Lwyx;Lwyx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ldz;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkcg;->a:Lwyx;

    .line 5
    .line 6
    iput-object p2, p0, Lkcg;->b:Lwyx;

    .line 7
    .line 8
    return-void
.end method

.method private static f(Lkcf;)Z
    .locals 1

    .line 1
    iget v0, p0, Lkcf;->c:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lkcf;->d:Ljava/lang/String;

    .line 6
    .line 7
    const-string v0, "placeholder"

    .line 8
    .line 9
    invoke-static {p0, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-nez p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x1

    .line 18
    :goto_0
    return p0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget-object p0, p0, Lkcg;->b:Lwyx;

    .line 2
    .line 3
    check-cast p0, Lxed;

    .line 4
    .line 5
    iget p0, p0, Lxed;->d:I

    .line 6
    .line 7
    return p0
.end method

.method public final b()I
    .locals 0

    .line 1
    iget-object p0, p0, Lkcg;->a:Lwyx;

    .line 2
    .line 3
    check-cast p0, Lxed;

    .line 4
    .line 5
    iget p0, p0, Lxed;->d:I

    .line 6
    .line 7
    return p0
.end method

.method public final d(II)Z
    .locals 3

    .line 1
    iget-object v0, p0, Lkcg;->a:Lwyx;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Lkcf;

    .line 8
    .line 9
    iget-object p0, p0, Lkcg;->b:Lwyx;

    .line 10
    .line 11
    invoke-virtual {p0, p2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lkcf;

    .line 16
    .line 17
    invoke-static {p1}, Lkcg;->f(Lkcf;)Z

    .line 18
    .line 19
    .line 20
    move-result p2

    .line 21
    const/4 v0, 0x1

    .line 22
    if-eqz p2, :cond_0

    .line 23
    .line 24
    invoke-static {p0}, Lkcg;->f(Lkcf;)Z

    .line 25
    .line 26
    .line 27
    move-result p2

    .line 28
    if-nez p2, :cond_2

    .line 29
    .line 30
    :cond_0
    iget p2, p1, Lkcf;->c:I

    .line 31
    .line 32
    iget v1, p1, Lkcf;->b:I

    .line 33
    .line 34
    invoke-static {p2, v1}, Ltqq;->e(II)I

    .line 35
    .line 36
    .line 37
    move-result p2

    .line 38
    iget v1, p0, Lkcf;->c:I

    .line 39
    .line 40
    iget v2, p0, Lkcf;->b:I

    .line 41
    .line 42
    invoke-static {v1, v2}, Ltqq;->e(II)I

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    if-ne p2, v1, :cond_1

    .line 47
    .line 48
    iget-object p1, p1, Lkcf;->a:Lkbi;

    .line 49
    .line 50
    iget-object p0, p0, Lkcf;->a:Lkbi;

    .line 51
    .line 52
    invoke-static {p1, p0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result p0

    .line 56
    if-nez p0, :cond_2

    .line 57
    .line 58
    :cond_1
    const/4 v0, 0x0

    .line 59
    :cond_2
    return v0
.end method

.method public final e(II)Z
    .locals 6

    .line 1
    iget-object v0, p0, Lkcg;->a:Lwyx;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Lkcf;

    .line 8
    .line 9
    iget-object p0, p0, Lkcg;->b:Lwyx;

    .line 10
    .line 11
    invoke-virtual {p0, p2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lkcf;

    .line 16
    .line 17
    iget-object p2, p1, Lkcf;->d:Ljava/lang/String;

    .line 18
    .line 19
    iget-object v0, p0, Lkcf;->d:Ljava/lang/String;

    .line 20
    .line 21
    invoke-static {p2, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result p2

    .line 25
    const/4 v0, 0x0

    .line 26
    if-eqz p2, :cond_1

    .line 27
    .line 28
    iget-object p2, p1, Lkcf;->a:Lkbi;

    .line 29
    .line 30
    iget-object v1, p2, Lkbi;->a:Lkbk;

    .line 31
    .line 32
    iget-object v2, p0, Lkcf;->a:Lkbi;

    .line 33
    .line 34
    iget-object v3, v2, Lkbi;->a:Lkbk;

    .line 35
    .line 36
    invoke-interface {v1}, Lkbk;->g()Z

    .line 37
    .line 38
    .line 39
    move-result v4

    .line 40
    invoke-interface {v3}, Lkbk;->g()Z

    .line 41
    .line 42
    .line 43
    move-result v5

    .line 44
    if-ne v4, v5, :cond_1

    .line 45
    .line 46
    invoke-interface {v1}, Lkbk;->h()Z

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    invoke-interface {v3}, Lkbk;->h()Z

    .line 51
    .line 52
    .line 53
    move-result v3

    .line 54
    if-ne v1, v3, :cond_1

    .line 55
    .line 56
    invoke-static {p1}, Lkcg;->f(Lkcf;)Z

    .line 57
    .line 58
    .line 59
    move-result p1

    .line 60
    if-eqz p1, :cond_0

    .line 61
    .line 62
    invoke-static {p0}, Lkcg;->f(Lkcf;)Z

    .line 63
    .line 64
    .line 65
    move-result p0

    .line 66
    if-eqz p0, :cond_0

    .line 67
    .line 68
    const/4 v0, 0x1

    .line 69
    goto :goto_0

    .line 70
    :cond_0
    invoke-static {p2, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    :cond_1
    :goto_0
    return v0
.end method
