.class public final Laatk;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static a:Laatj;


# direct methods
.method public static declared-synchronized a(Laatb;)Laate;
    .locals 2

    .line 1
    const-class v0, Laatk;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Laatk;->a:Laatj;

    .line 5
    .line 6
    if-nez v1, :cond_0

    .line 7
    .line 8
    new-instance v1, Laatj;

    .line 9
    .line 10
    invoke-direct {v1}, Lzxc;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v1, Laatk;->a:Laatj;

    .line 14
    .line 15
    :cond_0
    invoke-virtual {v1, p0}, Lzxc;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, Laate;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    .line 21
    monitor-exit v0

    .line 22
    return-object p0

    .line 23
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 24
    throw p0

    .line 25
    :catchall_0
    move-exception p0

    .line 26
    goto :goto_0
.end method

.method public static declared-synchronized b(Ljava/lang/String;)Laate;
    .locals 2

    .line 1
    const-class v0, Laatk;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    new-instance v1, Laatb;

    .line 5
    .line 6
    invoke-direct {v1, p0}, Laatb;-><init>(Ljava/lang/String;)V

    .line 7
    .line 8
    .line 9
    invoke-static {v1}, Laatk;->a(Laatb;)Laate;

    .line 10
    .line 11
    .line 12
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    monitor-exit v0

    .line 14
    return-object p0

    .line 15
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 16
    throw p0

    .line 17
    :catchall_0
    move-exception p0

    .line 18
    goto :goto_0
.end method
