.class public final Livd;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Locc;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Locc;

    .line 2
    .line 3
    const-string v1, "AiCoreClient"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Locc;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Livd;->a:Locc;

    .line 9
    .line 10
    return-void
.end method

.method public static a(Liva;Landroid/content/Context;)Lycb;
    .locals 2

    .line 1
    :try_start_0
    invoke-interface {p0}, Liva;->a()Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    goto :goto_0

    .line 6
    :catchall_0
    move-exception p0

    .line 7
    sget-object v0, Livd;->a:Locc;

    .line 8
    .line 9
    const-string v1, "Exception caught: %s"

    .line 10
    .line 11
    invoke-virtual {v0, v1, p0}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    invoke-static {p0, p1}, Livd;->e(Ljava/lang/Throwable;Landroid/content/Context;)V

    .line 15
    .line 16
    .line 17
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    :goto_0
    return-object p0
.end method

.method public static b(Livb;Ljava/lang/Object;Landroid/content/Context;)Lycb;
    .locals 1

    .line 1
    :try_start_0
    invoke-interface {p0, p1}, Livb;->a(Ljava/lang/Object;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    goto :goto_0

    .line 6
    :catchall_0
    move-exception p0

    .line 7
    sget-object p1, Livd;->a:Locc;

    .line 8
    .line 9
    const-string v0, "Exception caught: %s"

    .line 10
    .line 11
    invoke-virtual {p1, v0, p0}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    invoke-static {p0, p2}, Livd;->e(Ljava/lang/Throwable;Landroid/content/Context;)V

    .line 15
    .line 16
    .line 17
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    :goto_0
    return-object p0
.end method

.method public static c(Livc;Ljava/lang/Object;Ljava/lang/Object;Landroid/content/Context;)Lycb;
    .locals 0

    .line 1
    :try_start_0
    invoke-interface {p0, p1, p2}, Livc;->a(Ljava/lang/Object;Ljava/lang/Object;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    goto :goto_0

    .line 6
    :catchall_0
    move-exception p0

    .line 7
    sget-object p1, Livd;->a:Locc;

    .line 8
    .line 9
    const-string p2, "Exception caught: %s"

    .line 10
    .line 11
    invoke-virtual {p1, p2, p0}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    invoke-static {p0, p3}, Livd;->e(Ljava/lang/Throwable;Landroid/content/Context;)V

    .line 15
    .line 16
    .line 17
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    :goto_0
    return-object p0
.end method

.method public static d(Liva;Landroid/content/Context;Lj$/time/Duration;Ljava/util/concurrent/ScheduledExecutorService;)Lycb;
    .locals 0

    .line 1
    :try_start_0
    invoke-interface {p0}, Liva;->a()Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lorm;->i(Lycb;)Lorm;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p2, p3}, Lorm;->u(Lj$/time/Duration;Ljava/util/concurrent/ScheduledExecutorService;)Lorm;

    .line 10
    .line 11
    .line 12
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    goto :goto_0

    .line 14
    :catchall_0
    move-exception p0

    .line 15
    sget-object p2, Livd;->a:Locc;

    .line 16
    .line 17
    const-string p3, "Exception caught: %s"

    .line 18
    .line 19
    invoke-virtual {p2, p3, p0}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    invoke-static {p0, p1}, Livd;->e(Ljava/lang/Throwable;Landroid/content/Context;)V

    .line 23
    .line 24
    .line 25
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    :goto_0
    return-object p0
.end method

.method public static e(Ljava/lang/Throwable;Landroid/content/Context;)V
    .locals 0

    .line 1
    instance-of p0, p0, Ljava/lang/IllegalStateException;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-static {p1}, Lzxg;->d(Landroid/content/Context;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method
