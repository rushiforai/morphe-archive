.class public final Ladvd;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ladrp;

.field public final b:Laduv;

.field public c:Ljava/util/List;

.field public d:I

.field public final e:Ljava/util/List;

.field public final f:Lzxb;


# direct methods
.method public constructor <init>(Ladrp;Lzxb;Laduv;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ladvd;->a:Ladrp;

    .line 5
    .line 6
    iput-object p2, p0, Ladvd;->f:Lzxb;

    .line 7
    .line 8
    iput-object p3, p0, Ladvd;->b:Laduv;

    .line 9
    .line 10
    sget-object p2, Lacuo;->a:Lacuo;

    .line 11
    .line 12
    iput-object p2, p0, Ladvd;->c:Ljava/util/List;

    .line 13
    .line 14
    new-instance p2, Ljava/util/ArrayList;

    .line 15
    .line 16
    invoke-direct {p2}, Ljava/util/ArrayList;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object p2, p0, Ladvd;->e:Ljava/util/List;

    .line 20
    .line 21
    iget-object p2, p1, Ladrp;->i:Ladss;

    .line 22
    .line 23
    iget-object v0, p1, Ladrp;->g:Ljava/net/Proxy;

    .line 24
    .line 25
    iget-object p3, p3, Laduv;->c:Ladso;

    .line 26
    .line 27
    const/4 p3, 0x0

    .line 28
    if-eqz v0, :cond_0

    .line 29
    .line 30
    invoke-static {v0}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    const-string p2, "singletonList(...)"

    .line 35
    .line 36
    invoke-static {p1, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_0
    invoke-virtual {p2}, Ladss;->f()Ljava/net/URI;

    .line 41
    .line 42
    .line 43
    move-result-object p2

    .line 44
    invoke-virtual {p2}, Ljava/net/URI;->getHost()Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    const/4 v1, 0x1

    .line 49
    if-nez v0, :cond_1

    .line 50
    .line 51
    new-array p1, v1, [Ljava/net/Proxy;

    .line 52
    .line 53
    sget-object p2, Ljava/net/Proxy;->NO_PROXY:Ljava/net/Proxy;

    .line 54
    .line 55
    aput-object p2, p1, p3

    .line 56
    .line 57
    invoke-static {p1}, Ladtq;->g([Ljava/lang/Object;)Ljava/util/List;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    goto :goto_1

    .line 62
    :cond_1
    :try_start_0
    iget-object p1, p1, Ladrp;->h:Ljava/net/ProxySelector;

    .line 63
    .line 64
    invoke-virtual {p1, p2}, Ljava/net/ProxySelector;->select(Ljava/net/URI;)Ljava/util/List;

    .line 65
    .line 66
    .line 67
    move-result-object p1
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 68
    goto :goto_0

    .line 69
    :catch_0
    const/4 p1, 0x0

    .line 70
    :goto_0
    if-eqz p1, :cond_2

    .line 71
    .line 72
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 73
    .line 74
    .line 75
    move-result p2

    .line 76
    if-nez p2, :cond_2

    .line 77
    .line 78
    invoke-static {p1}, Ladtq;->f(Ljava/util/List;)Ljava/util/List;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    goto :goto_1

    .line 83
    :cond_2
    new-array p1, v1, [Ljava/net/Proxy;

    .line 84
    .line 85
    sget-object p2, Ljava/net/Proxy;->NO_PROXY:Ljava/net/Proxy;

    .line 86
    .line 87
    aput-object p2, p1, p3

    .line 88
    .line 89
    invoke-static {p1}, Ladtq;->g([Ljava/lang/Object;)Ljava/util/List;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    :goto_1
    iput-object p1, p0, Ladvd;->c:Ljava/util/List;

    .line 94
    .line 95
    iput p3, p0, Ladvd;->d:I

    .line 96
    .line 97
    iget-object p1, p0, Ladvd;->b:Laduv;

    .line 98
    .line 99
    iget-object p1, p1, Laduv;->c:Ladso;

    .line 100
    .line 101
    iget-object p0, p0, Ladvd;->c:Ljava/util/List;

    .line 102
    .line 103
    if-nez p0, :cond_3

    .line 104
    .line 105
    const-string p0, "proxies"

    .line 106
    .line 107
    invoke-static {p0}, Lacyo;->i(Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    :cond_3
    return-void
.end method


# virtual methods
.method public final a()Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Ladvd;->b()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Ladvd;->e:Ljava/util/List;

    .line 8
    .line 9
    invoke-interface {p0}, Ljava/util/Collection;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-eqz p0, :cond_0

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

.method public final b()Z
    .locals 1

    .line 1
    iget v0, p0, Ladvd;->d:I

    .line 2
    .line 3
    iget-object p0, p0, Ladvd;->c:Ljava/util/List;

    .line 4
    .line 5
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-ge v0, p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method
