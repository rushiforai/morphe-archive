.class public final Ladum;
.super Ladzq;
.source "PG"


# instance fields
.field final synthetic a:Laduo;

.field private final b:J

.field private final d:Z

.field private e:J

.field private f:Z

.field private g:Z

.field private h:Z


# direct methods
.method public constructor <init>(Laduo;Laeao;JZ)V
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "delegate"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iput-object p1, p0, Ladum;->a:Laduo;

    .line 9
    .line 10
    invoke-direct {p0, p2}, Ladzq;-><init>(Laeao;)V

    .line 11
    .line 12
    .line 13
    iput-wide p3, p0, Ladum;->b:J

    .line 14
    .line 15
    iput-boolean p5, p0, Ladum;->d:Z

    .line 16
    .line 17
    const/4 p1, 0x1

    .line 18
    iput-boolean p1, p0, Ladum;->f:Z

    .line 19
    .line 20
    const-wide/16 p1, 0x0

    .line 21
    .line 22
    cmp-long p1, p3, p1

    .line 23
    .line 24
    if-nez p1, :cond_1

    .line 25
    .line 26
    const/4 p1, 0x0

    .line 27
    invoke-virtual {p0, p1}, Ladum;->c(Ljava/io/IOException;)Ljava/io/IOException;

    .line 28
    .line 29
    .line 30
    :cond_1
    return-void
.end method


# virtual methods
.method public final b(Ladzg;J)J
    .locals 8

    .line 1
    const-string p2, "expected "

    .line 2
    .line 3
    iget-boolean p3, p0, Ladum;->h:Z

    .line 4
    .line 5
    if-nez p3, :cond_5

    .line 6
    .line 7
    :try_start_0
    iget-object p3, p0, Ladzq;->c:Laeao;

    .line 8
    .line 9
    const-wide/16 v0, 0x2000

    .line 10
    .line 11
    invoke-interface {p3, p1, v0, v1}, Laeao;->b(Ladzg;J)J

    .line 12
    .line 13
    .line 14
    move-result-wide v0

    .line 15
    iget-boolean p1, p0, Ladum;->f:Z

    .line 16
    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    const/4 p1, 0x0

    .line 20
    iput-boolean p1, p0, Ladum;->f:Z

    .line 21
    .line 22
    iget-object p1, p0, Ladum;->a:Laduo;

    .line 23
    .line 24
    iget-object p1, p1, Laduo;->a:Laduv;

    .line 25
    .line 26
    iget-object p1, p1, Laduv;->c:Ladso;

    .line 27
    .line 28
    :cond_0
    const-wide/16 v2, -0x1

    .line 29
    .line 30
    cmp-long p1, v0, v2

    .line 31
    .line 32
    const/4 p3, 0x0

    .line 33
    if-nez p1, :cond_1

    .line 34
    .line 35
    invoke-virtual {p0, p3}, Ladum;->c(Ljava/io/IOException;)Ljava/io/IOException;

    .line 36
    .line 37
    .line 38
    move-wide v0, v2

    .line 39
    goto :goto_0

    .line 40
    :cond_1
    iget-wide v4, p0, Ladum;->e:J

    .line 41
    .line 42
    add-long/2addr v4, v0

    .line 43
    iget-wide v6, p0, Ladum;->b:J

    .line 44
    .line 45
    cmp-long p1, v6, v2

    .line 46
    .line 47
    if-eqz p1, :cond_2

    .line 48
    .line 49
    cmp-long p1, v4, v6

    .line 50
    .line 51
    if-lez p1, :cond_2

    .line 52
    .line 53
    new-instance p1, Ljava/net/ProtocolException;

    .line 54
    .line 55
    new-instance p3, Ljava/lang/StringBuilder;

    .line 56
    .line 57
    invoke-direct {p3, p2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {p3, v6, v7}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    const-string p2, " bytes but received "

    .line 64
    .line 65
    invoke-virtual {p3, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    invoke-virtual {p3, v4, v5}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 69
    .line 70
    .line 71
    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object p2

    .line 75
    invoke-direct {p1, p2}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    throw p1

    .line 79
    :cond_2
    iput-wide v4, p0, Ladum;->e:J

    .line 80
    .line 81
    iget-object p1, p0, Ladum;->a:Laduo;

    .line 82
    .line 83
    iget-object p1, p1, Laduo;->b:Ladvs;

    .line 84
    .line 85
    invoke-interface {p1}, Ladvs;->k()Z

    .line 86
    .line 87
    .line 88
    move-result p1

    .line 89
    if-eqz p1, :cond_3

    .line 90
    .line 91
    invoke-virtual {p0, p3}, Ladum;->c(Ljava/io/IOException;)Ljava/io/IOException;
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 92
    .line 93
    .line 94
    :cond_3
    :goto_0
    return-wide v0

    .line 95
    :catch_0
    move-exception p1

    .line 96
    invoke-virtual {p0, p1}, Ladum;->c(Ljava/io/IOException;)Ljava/io/IOException;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    if-nez p0, :cond_4

    .line 101
    .line 102
    invoke-static {}, Lacyo;->g()V

    .line 103
    .line 104
    .line 105
    :cond_4
    throw p0

    .line 106
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 107
    .line 108
    const-string p1, "closed"

    .line 109
    .line 110
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    throw p0
.end method

.method public final c(Ljava/io/IOException;)Ljava/io/IOException;
    .locals 3

    .line 1
    iget-boolean v0, p0, Ladum;->g:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Ladum;->g:Z

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    if-nez p1, :cond_0

    .line 10
    .line 11
    iget-boolean v2, p0, Ladum;->f:Z

    .line 12
    .line 13
    if-eqz v2, :cond_0

    .line 14
    .line 15
    iput-boolean v1, p0, Ladum;->f:Z

    .line 16
    .line 17
    iget-object v2, p0, Ladum;->a:Laduo;

    .line 18
    .line 19
    iget-object v2, v2, Laduo;->a:Laduv;

    .line 20
    .line 21
    iget-object v2, v2, Laduv;->c:Ladso;

    .line 22
    .line 23
    :cond_0
    iget-object v2, p0, Ladum;->a:Laduo;

    .line 24
    .line 25
    iget-boolean p0, p0, Ladum;->d:Z

    .line 26
    .line 27
    invoke-virtual {v2, p0, v0, v1, p1}, Laduo;->g(ZZZLjava/io/IOException;)Ljava/io/IOException;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    :cond_1
    return-object p1
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Ladum;->h:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Ladum;->h:Z

    .line 7
    .line 8
    :try_start_0
    invoke-super {p0}, Ladzq;->close()V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-virtual {p0, v0}, Ladum;->c(Ljava/io/IOException;)Ljava/io/IOException;
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void

    .line 16
    :catch_0
    move-exception v0

    .line 17
    invoke-virtual {p0, v0}, Ladum;->c(Ljava/io/IOException;)Ljava/io/IOException;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    if-nez p0, :cond_1

    .line 22
    .line 23
    invoke-static {}, Lacyo;->g()V

    .line 24
    .line 25
    .line 26
    :cond_1
    throw p0
.end method
