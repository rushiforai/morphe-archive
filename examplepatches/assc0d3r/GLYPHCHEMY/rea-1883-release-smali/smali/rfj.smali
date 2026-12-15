.class public final Lrfj;
.super Lrfh;
.source "PG"


# direct methods
.method public constructor <init>(Lomh;I)V
    .locals 1

    .line 1
    new-instance v0, Lwrt;

    .line 2
    .line 3
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 4
    .line 5
    .line 6
    invoke-direct {v0, p1}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    sget-object p1, Lrfk;->a:Lrfk;

    .line 10
    .line 11
    invoke-direct {p0, v0, p1, p2}, Lrfh;-><init>(Lwrk;Lrfk;I)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public static a(Lomh;)Lrfj;
    .locals 2

    .line 1
    new-instance v0, Lrfj;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p0, v1}, Lrfj;-><init>(Lomh;I)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {v0}, Lrfh;->j()V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method

.method public static n(Lomh;I)Lrfj;
    .locals 1

    .line 1
    new-instance v0, Lrfj;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1}, Lrfj;-><init>(Lomh;I)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0}, Lrfh;->j()V

    .line 7
    .line 8
    .line 9
    return-object v0
.end method

.method public static o(Lomh;Lskw;)Z
    .locals 2

    .line 1
    new-instance v0, Lrfj;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, p0, v1}, Lrfj;-><init>(Lomh;I)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {v0, p1}, Lrfh;->k(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public static q(Lomh;)Z
    .locals 2

    .line 1
    new-instance v0, Lrfj;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p0, v1}, Lrfj;-><init>(Lomh;I)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {v0}, Lrfj;->p()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method


# virtual methods
.method public final bridge synthetic b(Ljava/lang/String;)Ljava/lang/Object;
    .locals 1

    .line 1
    const-string p0, "|"

    .line 2
    .line 3
    invoke-virtual {p1, p0}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-lez p0, :cond_0

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-virtual {p1, v0, p0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-static {p0}, Lskw;->h(Ljava/lang/String;)Lskw;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    if-nez p1, :cond_2

    .line 19
    .line 20
    new-instance p1, Lsku;

    .line 21
    .line 22
    invoke-direct {p1}, Lsku;-><init>()V

    .line 23
    .line 24
    .line 25
    invoke-virtual {p1, p0}, Lsku;->b(Ljava/lang/String;)Lskw;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    invoke-static {p1}, Lskw;->h(Ljava/lang/String;)Lskw;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    if-nez p0, :cond_1

    .line 35
    .line 36
    new-instance p0, Lsku;

    .line 37
    .line 38
    invoke-direct {p0}, Lsku;-><init>()V

    .line 39
    .line 40
    .line 41
    invoke-virtual {p0, p1}, Lsku;->b(Ljava/lang/String;)Lskw;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    goto :goto_0

    .line 46
    :cond_1
    move-object p1, p0

    .line 47
    :cond_2
    :goto_0
    return-object p1
.end method

.method public final bridge synthetic c(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    check-cast p1, Lskw;

    .line 2
    .line 3
    if-eqz p1, :cond_0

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

.method public final bridge synthetic d(Ljava/lang/Object;Lxaf;)Z
    .locals 0

    .line 1
    check-cast p1, Lskw;

    .line 2
    .line 3
    invoke-virtual {p1, p2}, Lskw;->i(Ljava/util/Collection;)Lskw;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public final e(Ljava/util/Locale;)Z
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-static {p1}, Lskw;->e(Ljava/util/Locale;)Lskw;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-virtual {p0, p1}, Lrfh;->k(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method public final f()Z
    .locals 3

    .line 1
    invoke-static {}, Lphn;->a()Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lrhm;

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    invoke-direct {v1, v2}, Lrhm;-><init>(I)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 12
    .line 13
    .line 14
    new-instance v2, Lxau;

    .line 15
    .line 16
    invoke-direct {v2, v0, v1}, Lxau;-><init>(Ljava/lang/Iterable;Lwqz;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p0, v2}, Lrfh;->l(Ljava/lang/Iterable;)Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    return p0
.end method

.method public final g(Ljava/lang/Iterable;)Z
    .locals 2

    .line 1
    new-instance v0, Loxp;

    .line 2
    .line 3
    const/16 v1, 0x14

    .line 4
    .line 5
    invoke-direct {v0, v1}, Loxp;-><init>(I)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 9
    .line 10
    .line 11
    new-instance v1, Lxau;

    .line 12
    .line 13
    invoke-direct {v1, p1, v0}, Lxau;-><init>(Ljava/lang/Iterable;Lwqz;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0, v1}, Lrfh;->l(Ljava/lang/Iterable;)Z

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    return p0
.end method

.method public final m()Z
    .locals 2

    .line 1
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-class v1, Lphf;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lphf;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    iget-object v0, v0, Lphf;->a:Lpho;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 v0, 0x0

    .line 19
    :goto_0
    invoke-static {v0}, Lphf;->f(Lpho;)Ljava/util/Locale;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    if-nez v0, :cond_1

    .line 24
    .line 25
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    :cond_1
    invoke-virtual {p0, v0}, Lrfj;->e(Ljava/util/Locale;)Z

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    return p0
.end method

.method public final p()Z
    .locals 3

    .line 1
    invoke-static {}, Laakf;->l()Lpho;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {p0, v0}, Lrfj;->e(Ljava/util/Locale;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-interface {v0}, Lpho;->i()Lskw;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    invoke-virtual {p0, v1}, Lrfh;->k(Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    const/4 v2, 0x1

    .line 25
    if-nez v1, :cond_1

    .line 26
    .line 27
    invoke-interface {v0}, Lpho;->j()Lxaf;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-virtual {v0}, Lxaf;->isEmpty()Z

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    if-nez v1, :cond_2

    .line 36
    .line 37
    invoke-virtual {p0, v0}, Lrfh;->l(Ljava/lang/Iterable;)Z

    .line 38
    .line 39
    .line 40
    move-result p0

    .line 41
    if-eqz p0, :cond_2

    .line 42
    .line 43
    :cond_1
    move p0, v2

    .line 44
    goto :goto_0

    .line 45
    :cond_2
    const/4 p0, 0x0

    .line 46
    :goto_0
    return p0
.end method
