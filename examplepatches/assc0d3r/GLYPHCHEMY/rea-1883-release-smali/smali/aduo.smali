.class public final Laduo;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Laduv;

.field public final b:Ladvs;

.field public c:Z

.field public d:Z

.field public final e:Ladur;


# direct methods
.method public constructor <init>(Laduv;Ladur;Ladvs;)V
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "finder"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Laduo;->a:Laduv;

    .line 12
    .line 13
    iput-object p2, p0, Laduo;->e:Ladur;

    .line 14
    .line 15
    iput-object p3, p0, Laduo;->b:Ladvs;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final a(Z)Ladtc;
    .locals 1

    .line 1
    :try_start_0
    iget-object v0, p0, Laduo;->b:Ladvs;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ladvs;->b(Z)Ladtc;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    iput-object p0, p1, Ladtc;->i:Laduo;
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 10
    .line 11
    :cond_0
    return-object p1

    .line 12
    :catch_0
    move-exception p1

    .line 13
    iget-object v0, p0, Laduo;->a:Laduv;

    .line 14
    .line 15
    iget-object v0, v0, Laduv;->c:Ladso;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Laduo;->f(Ljava/io/IOException;)V

    .line 18
    .line 19
    .line 20
    throw p1
.end method

.method public final b()Laduw;
    .locals 1

    .line 1
    iget-object p0, p0, Laduo;->b:Ladvs;

    .line 2
    .line 3
    invoke-interface {p0}, Ladvs;->c()Ladvr;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    instance-of v0, p0, Laduw;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    check-cast p0, Laduw;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    :goto_0
    if-eqz p0, :cond_1

    .line 16
    .line 17
    return-object p0

    .line 18
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 19
    .line 20
    const-string v0, "no connection for CONNECT tunnels"

    .line 21
    .line 22
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    throw p0
.end method

.method public final c()V
    .locals 0

    .line 1
    iget-object p0, p0, Laduo;->b:Ladvs;

    .line 2
    .line 3
    invoke-interface {p0}, Ladvs;->c()Ladvr;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {p0}, Ladvr;->g()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final d()V
    .locals 7

    .line 1
    iget-object v0, p0, Laduo;->a:Laduv;

    .line 2
    .line 3
    const/4 v5, 0x0

    .line 4
    const/4 v6, 0x0

    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    const/4 v4, 0x0

    .line 8
    move-object v1, p0

    .line 9
    invoke-virtual/range {v0 .. v6}, Laduv;->c(Laduo;ZZZZLjava/io/IOException;)Ljava/io/IOException;

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final e()V
    .locals 0

    .line 1
    iget-object p0, p0, Laduo;->a:Laduv;

    .line 2
    .line 3
    iget-object p0, p0, Laduv;->c:Ladso;

    .line 4
    .line 5
    return-void
.end method

.method public final f(Ljava/io/IOException;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Laduo;->d:Z

    .line 3
    .line 4
    iget-object v0, p0, Laduo;->b:Ladvs;

    .line 5
    .line 6
    invoke-interface {v0}, Ladvs;->c()Ladvr;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iget-object p0, p0, Laduo;->a:Laduv;

    .line 11
    .line 12
    invoke-interface {v0, p0, p1}, Ladvr;->h(Laduv;Ljava/io/IOException;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final g(ZZZLjava/io/IOException;)Ljava/io/IOException;
    .locals 7

    .line 1
    if-eqz p4, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0, p4}, Laduo;->f(Ljava/io/IOException;)V

    .line 4
    .line 5
    .line 6
    :cond_0
    if-eqz p3, :cond_2

    .line 7
    .line 8
    iget-object v0, p0, Laduo;->a:Laduv;

    .line 9
    .line 10
    if-eqz p4, :cond_1

    .line 11
    .line 12
    iget-object v0, v0, Laduv;->c:Ladso;

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_1
    iget-object v0, v0, Laduv;->c:Ladso;

    .line 16
    .line 17
    :cond_2
    :goto_0
    if-eqz p2, :cond_4

    .line 18
    .line 19
    iget-object v0, p0, Laduo;->a:Laduv;

    .line 20
    .line 21
    if-eqz p4, :cond_3

    .line 22
    .line 23
    iget-object v0, v0, Laduv;->c:Ladso;

    .line 24
    .line 25
    goto :goto_1

    .line 26
    :cond_3
    iget-object v0, v0, Laduv;->c:Ladso;

    .line 27
    .line 28
    :cond_4
    :goto_1
    iget-object v0, p0, Laduo;->a:Laduv;

    .line 29
    .line 30
    const/4 v1, 0x1

    .line 31
    const/4 v2, 0x0

    .line 32
    if-eqz p3, :cond_5

    .line 33
    .line 34
    if-nez p1, :cond_5

    .line 35
    .line 36
    move v3, v2

    .line 37
    move v2, v1

    .line 38
    goto :goto_2

    .line 39
    :cond_5
    move v3, v2

    .line 40
    :goto_2
    if-eqz p2, :cond_6

    .line 41
    .line 42
    if-nez p1, :cond_6

    .line 43
    .line 44
    move v4, v3

    .line 45
    move v3, v1

    .line 46
    goto :goto_3

    .line 47
    :cond_6
    move v4, v3

    .line 48
    :goto_3
    if-eqz p3, :cond_7

    .line 49
    .line 50
    if-eqz p1, :cond_7

    .line 51
    .line 52
    move v5, v1

    .line 53
    goto :goto_4

    .line 54
    :cond_7
    move v5, v4

    .line 55
    :goto_4
    if-eqz p2, :cond_8

    .line 56
    .line 57
    if-eqz p1, :cond_8

    .line 58
    .line 59
    move-object v6, p4

    .line 60
    move v4, v1

    .line 61
    move-object v1, p0

    .line 62
    goto :goto_5

    .line 63
    :cond_8
    move-object v1, p0

    .line 64
    move-object v6, p4

    .line 65
    :goto_5
    invoke-virtual/range {v0 .. v6}, Laduv;->c(Laduo;ZZZZLjava/io/IOException;)Ljava/io/IOException;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    return-object p0
.end method
