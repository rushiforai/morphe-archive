.class public final Ladvj;
.super Laduc;
.source "PG"


# instance fields
.field public final a:Ladsm;

.field private final f:Ladsn;

.field private final g:Ljava/util/concurrent/atomic/AtomicReference;


# direct methods
.method public constructor <init>(Laduf;Ladsn;Ladsm;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string p1, "taskRunner"

    .line 4
    .line 5
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p1, p3, Ladsm;->a:Ljava/lang/String;

    .line 9
    .line 10
    const-string v0, " dns"

    .line 11
    .line 12
    invoke-virtual {p1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    const/4 v0, 0x0

    .line 17
    invoke-direct {p0, p1, v0}, Laduc;-><init>(Ljava/lang/String;Z)V

    .line 18
    .line 19
    .line 20
    iput-object p2, p0, Ladvj;->f:Ladsn;

    .line 21
    .line 22
    iput-object p3, p0, Ladvj;->a:Ladsm;

    .line 23
    .line 24
    new-instance p1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 25
    .line 26
    sget-object p2, Ladvg;->a:Ladvg;

    .line 27
    .line 28
    invoke-direct {p1, p2}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    iput-object p1, p0, Ladvj;->g:Ljava/util/concurrent/atomic/AtomicReference;

    .line 32
    .line 33
    return-void
.end method


# virtual methods
.method public final a()J
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    :try_start_0
    iget-object v1, p0, Ladvj;->f:Ladsn;

    .line 3
    .line 4
    iget-object v2, p0, Ladvj;->a:Ladsm;

    .line 5
    .line 6
    iget-object v2, v2, Ladsm;->a:Ljava/lang/String;

    .line 7
    .line 8
    invoke-interface {v1, v2}, Ladsn;->a(Ljava/lang/String;)Ljava/util/List;

    .line 9
    .line 10
    .line 11
    iget-object v1, p0, Ladvj;->g:Ljava/util/concurrent/atomic/AtomicReference;

    .line 12
    .line 13
    sget-object v2, Ladvf;->a:Ladvf;

    .line 14
    .line 15
    new-instance v3, Lzty;

    .line 16
    .line 17
    const/16 v4, 0x12

    .line 18
    .line 19
    invoke-direct {v3, v4}, Lzty;-><init>(I)V

    .line 20
    .line 21
    .line 22
    invoke-static {v1, v2, v3}, Ladtq;->c(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;Lacxs;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    check-cast v1, Ladvi;

    .line 27
    .line 28
    instance-of v2, v1, Ladvh;

    .line 29
    .line 30
    if-eqz v2, :cond_0

    .line 31
    .line 32
    check-cast v1, Ladvh;

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    move-object v1, v0

    .line 36
    :goto_0
    if-eqz v1, :cond_2

    .line 37
    .line 38
    throw v0
    :try_end_0
    .catch Ljava/net/UnknownHostException; {:try_start_0 .. :try_end_0} :catch_0

    .line 39
    :catch_0
    iget-object p0, p0, Ladvj;->g:Ljava/util/concurrent/atomic/AtomicReference;

    .line 40
    .line 41
    sget-object v1, Ladvf;->a:Ladvf;

    .line 42
    .line 43
    new-instance v2, Lzty;

    .line 44
    .line 45
    const/16 v3, 0x13

    .line 46
    .line 47
    invoke-direct {v2, v3}, Lzty;-><init>(I)V

    .line 48
    .line 49
    .line 50
    invoke-static {p0, v1, v2}, Ladtq;->c(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;Lacxs;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    check-cast p0, Ladvi;

    .line 55
    .line 56
    instance-of v1, p0, Ladvh;

    .line 57
    .line 58
    if-eqz v1, :cond_1

    .line 59
    .line 60
    check-cast p0, Ladvh;

    .line 61
    .line 62
    goto :goto_1

    .line 63
    :cond_1
    move-object p0, v0

    .line 64
    :goto_1
    if-nez p0, :cond_3

    .line 65
    .line 66
    :cond_2
    const-wide/16 v0, -0x1

    .line 67
    .line 68
    return-wide v0

    .line 69
    :cond_3
    throw v0
.end method
