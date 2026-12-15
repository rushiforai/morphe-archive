.class public final synthetic Labwa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Labwa;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget p0, p0, Labwa;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    check-cast p1, Landroid/content/Context;

    .line 6
    .line 7
    sget-object p0, Labvn;->a:Ljava/lang/String;

    .line 8
    .line 9
    if-nez p0, :cond_3

    .line 10
    .line 11
    const-class v0, Labvn;

    .line 12
    .line 13
    monitor-enter v0

    .line 14
    :try_start_0
    sget-object p0, Labvn;->a:Ljava/lang/String;

    .line 15
    .line 16
    if-nez p0, :cond_0

    .line 17
    .line 18
    const-string p0, "com.google.android.gms.clearcut_client"

    .line 19
    .line 20
    invoke-static {p1, p0}, Lvcw;->e(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    sput-object p0, Labvn;->a:Ljava/lang/String;

    .line 25
    .line 26
    :cond_0
    monitor-exit v0

    .line 27
    goto :goto_2

    .line 28
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 29
    throw p0

    .line 30
    :catchall_0
    move-exception p0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    check-cast p1, Landroid/content/Context;

    .line 33
    .line 34
    sget-object p0, Labwb;->a:Ljava/lang/String;

    .line 35
    .line 36
    if-nez p0, :cond_3

    .line 37
    .line 38
    const-class v0, Labwb;

    .line 39
    .line 40
    monitor-enter v0

    .line 41
    :try_start_1
    sget-object p0, Labwb;->a:Ljava/lang/String;

    .line 42
    .line 43
    if-nez p0, :cond_2

    .line 44
    .line 45
    const-string p0, "com.google.android.libraries.performance.primes"

    .line 46
    .line 47
    invoke-static {p1, p0}, Lvcw;->e(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    sput-object p0, Labwb;->a:Ljava/lang/String;

    .line 52
    .line 53
    :cond_2
    monitor-exit v0

    .line 54
    goto :goto_2

    .line 55
    :goto_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 56
    throw p0

    .line 57
    :catchall_1
    move-exception p0

    .line 58
    goto :goto_1

    .line 59
    :cond_3
    :goto_2
    return-object p0
.end method
