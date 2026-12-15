.class public final Labzy;
.super Labzx;
.source "PG"


# instance fields
.field public final a:Lackz;

.field public final b:Laceg;


# direct methods
.method public constructor <init>(Lacdv;Landroid/content/Context;Lzws;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Labzx;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Laceg;

    .line 5
    .line 6
    invoke-direct {v0}, Laceg;-><init>()V

    .line 7
    .line 8
    .line 9
    invoke-virtual {p2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 10
    .line 11
    .line 12
    iput-object p2, v0, Laceg;->a:Landroid/content/Context;

    .line 13
    .line 14
    iput-object p3, v0, Laceg;->g:Lzws;

    .line 15
    .line 16
    iput-object v0, p0, Labzy;->b:Laceg;

    .line 17
    .line 18
    new-instance p2, Lackz;

    .line 19
    .line 20
    iget-object p3, p1, Lacdv;->a:Landroid/content/Intent;

    .line 21
    .line 22
    invoke-virtual {p3}, Landroid/content/Intent;->getPackage()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p3

    .line 26
    if-eqz p3, :cond_0

    .line 27
    .line 28
    iget-object p3, p1, Lacdv;->a:Landroid/content/Intent;

    .line 29
    .line 30
    invoke-virtual {p3}, Landroid/content/Intent;->getPackage()Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p3

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    iget-object p3, p1, Lacdv;->a:Landroid/content/Intent;

    .line 36
    .line 37
    invoke-virtual {p3}, Landroid/content/Intent;->getComponent()Landroid/content/ComponentName;

    .line 38
    .line 39
    .line 40
    move-result-object p3

    .line 41
    invoke-virtual {p3}, Landroid/content/ComponentName;->getPackageName()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object p3

    .line 45
    :goto_0
    invoke-direct {p2, p1, p3, v0}, Lackz;-><init>(Ljava/net/SocketAddress;Ljava/lang/String;Lacku;)V

    .line 46
    .line 47
    .line 48
    iput-object p2, p0, Labzy;->a:Lackz;

    .line 49
    .line 50
    const-wide/16 p1, 0x3c

    .line 51
    .line 52
    sget-object p3, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 53
    .line 54
    invoke-virtual {p0, p1, p2, p3}, Labzy;->i(JLjava/util/concurrent/TimeUnit;)V

    .line 55
    .line 56
    .line 57
    return-void
.end method

.method public static h(Lacdv;Landroid/content/Context;)Labzy;
    .locals 3

    .line 1
    new-instance v0, Labzy;

    .line 2
    .line 3
    new-instance v1, Lzws;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v1, v2}, Lzws;-><init>([B)V

    .line 7
    .line 8
    .line 9
    invoke-direct {v0, p0, p1, v1}, Labzy;-><init>(Lacdv;Landroid/content/Context;Lzws;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method


# virtual methods
.method public final a()Lacbh;
    .locals 4

    .line 1
    iget-object v0, p0, Labzy;->a:Lackz;

    .line 2
    .line 3
    iget-object v1, v0, Lackz;->g:Lacls;

    .line 4
    .line 5
    if-eqz v1, :cond_2

    .line 6
    .line 7
    iget-object v2, p0, Labzy;->b:Laceg;

    .line 8
    .line 9
    iput-object v1, v2, Laceg;->b:Lacls;

    .line 10
    .line 11
    sget-object v1, Lacdw;->a:Lacck;

    .line 12
    .line 13
    iget-object v2, v2, Laceg;->a:Landroid/content/Context;

    .line 14
    .line 15
    iget-object v3, v0, Lackz;->l:Ljava/util/IdentityHashMap;

    .line 16
    .line 17
    if-nez v3, :cond_0

    .line 18
    .line 19
    new-instance v3, Ljava/util/IdentityHashMap;

    .line 20
    .line 21
    invoke-direct {v3}, Ljava/util/IdentityHashMap;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object v3, v0, Lackz;->l:Ljava/util/IdentityHashMap;

    .line 25
    .line 26
    :cond_0
    iget-object v0, v0, Lackz;->l:Ljava/util/IdentityHashMap;

    .line 27
    .line 28
    if-eqz v2, :cond_1

    .line 29
    .line 30
    invoke-virtual {v0, v1, v2}, Ljava/util/IdentityHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    invoke-super {p0}, Labzx;->a()Lacbh;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    return-object p0

    .line 38
    :cond_1
    new-instance p0, Ljava/lang/NullPointerException;

    .line 39
    .line 40
    const-string v0, "value"

    .line 41
    .line 42
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    throw p0

    .line 46
    :cond_2
    new-instance p0, Ljava/lang/NullPointerException;

    .line 47
    .line 48
    const-string v0, "offloadExecutorPool"

    .line 49
    .line 50
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    throw p0
.end method

.method public final b()Lacbj;
    .locals 0

    .line 1
    iget-object p0, p0, Labzy;->a:Lackz;

    .line 2
    .line 3
    return-object p0
.end method

.method public final i(JLjava/util/concurrent/TimeUnit;)V
    .locals 0

    .line 1
    iget-object p0, p0, Labzy;->a:Lackz;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2, p3}, Lackz;->d(JLjava/util/concurrent/TimeUnit;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final j(Ljava/util/concurrent/ScheduledExecutorService;)V
    .locals 2

    .line 1
    new-instance v0, Lacoa;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p1, v1}, Lacoa;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Labzy;->b:Laceg;

    .line 8
    .line 9
    iput-object v0, p0, Laceg;->c:Lacls;

    .line 10
    .line 11
    return-void
.end method

.method public final k(Lacec;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Labzy;->b:Laceg;

    .line 4
    .line 5
    iput-object p1, p0, Laceg;->d:Lacec;

    .line 6
    .line 7
    return-void

    .line 8
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 9
    .line 10
    const-string p1, "securityPolicy"

    .line 11
    .line 12
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    throw p0
.end method

.method public final l(Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    iget-object p0, p0, Labzy;->a:Lackz;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lackz;->c(Ljava/util/concurrent/Executor;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
