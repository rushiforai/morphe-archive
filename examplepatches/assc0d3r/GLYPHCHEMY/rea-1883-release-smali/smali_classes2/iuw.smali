.class public final Liuw;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public volatile a:Livu;

.field private final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Liuw;->b:Ljava/lang/Object;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Landroid/content/Context;Lqhw;Lycf;)Livg;
    .locals 6

    .line 1
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v1

    .line 5
    iget-object p1, p0, Liuw;->a:Livu;

    .line 6
    .line 7
    if-nez p1, :cond_1

    .line 8
    .line 9
    iget-object v2, p0, Liuw;->b:Ljava/lang/Object;

    .line 10
    .line 11
    monitor-enter v2

    .line 12
    :try_start_0
    iget-object p1, p0, Liuw;->a:Livu;

    .line 13
    .line 14
    if-nez p1, :cond_0

    .line 15
    .line 16
    new-instance p1, Livu;

    .line 17
    .line 18
    invoke-virtual {v1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-direct {p1, v0}, Livu;-><init>(Landroid/content/Context;)V

    .line 23
    .line 24
    .line 25
    iput-object p1, p0, Liuw;->a:Livu;

    .line 26
    .line 27
    :cond_0
    monitor-exit v2

    .line 28
    goto :goto_1

    .line 29
    :goto_0
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 30
    throw p0

    .line 31
    :catchall_0
    move-exception v0

    .line 32
    move-object p0, v0

    .line 33
    goto :goto_0

    .line 34
    :cond_1
    :goto_1
    move-object v3, p1

    .line 35
    new-instance p0, Livn;

    .line 36
    .line 37
    new-instance v0, Liuv;

    .line 38
    .line 39
    const/4 v5, 0x0

    .line 40
    move-object v2, p2

    .line 41
    move-object v4, p3

    .line 42
    invoke-direct/range {v0 .. v5}, Liuv;-><init>(Landroid/content/Context;Lqhw;Livu;Lycf;I)V

    .line 43
    .line 44
    .line 45
    move-object p1, v0

    .line 46
    new-instance v0, Liuv;

    .line 47
    .line 48
    const/4 v5, 0x2

    .line 49
    invoke-direct/range {v0 .. v5}, Liuv;-><init>(Landroid/content/Context;Lqhw;Livu;Lycf;I)V

    .line 50
    .line 51
    .line 52
    new-instance p2, Lttc;

    .line 53
    .line 54
    const/4 p3, 0x1

    .line 55
    invoke-direct {p2, v1, v2, v4, p3}, Lttc;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 56
    .line 57
    .line 58
    invoke-direct {p0, p1, v0, p2}, Livn;-><init>(Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/Supplier;)V

    .line 59
    .line 60
    .line 61
    return-object p0
.end method
