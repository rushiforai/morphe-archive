.class public final Lorg;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Runnable;

.field private final b:Lycf;

.field private c:Lycb;

.field private d:Lorh;


# direct methods
.method public constructor <init>(Ljava/lang/Runnable;Lycf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lorg;->a:Ljava/lang/Runnable;

    .line 5
    .line 6
    iput-object p2, p0, Lorg;->b:Lycf;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    iget-object v0, p0, Lorg;->d:Lorh;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-interface {v0}, Lorh;->close()V

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Lorg;->d:Lorh;

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lorg;->c:Lycb;

    .line 12
    .line 13
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 14
    .line 15
    .line 16
    iput-object v1, p0, Lorg;->c:Lycb;

    .line 17
    .line 18
    return-void
.end method

.method public final b(Lcdh;Lj$/time/Duration;)V
    .locals 1

    .line 1
    sget-object v0, Lcdb;->d:Lcdb;

    .line 2
    .line 3
    invoke-virtual {p0, p1, v0, p2}, Lorg;->c(Lcdh;Lcdb;Lj$/time/Duration;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(Lcdh;Lcdb;Lj$/time/Duration;)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lorg;->a()V

    .line 2
    .line 3
    .line 4
    invoke-static {p3}, Lxzb;->b(Lj$/time/Duration;)J

    .line 5
    .line 6
    .line 7
    move-result-wide v0

    .line 8
    const-wide/16 v2, 0x0

    .line 9
    .line 10
    cmp-long p3, v0, v2

    .line 11
    .line 12
    if-lez p3, :cond_0

    .line 13
    .line 14
    new-instance p3, Lorv;

    .line 15
    .line 16
    invoke-direct {p3}, Lorv;-><init>()V

    .line 17
    .line 18
    .line 19
    new-instance v2, Lmap;

    .line 20
    .line 21
    const/16 v3, 0x13

    .line 22
    .line 23
    invoke-direct {v2, p0, v3}, Lmap;-><init>(Ljava/lang/Object;I)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p3, v2}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 27
    .line 28
    .line 29
    iput-object p1, p3, Lorv;->b:Lcdh;

    .line 30
    .line 31
    iput-object p2, p3, Lorv;->c:Lcdb;

    .line 32
    .line 33
    iget-object p1, p0, Lorg;->b:Lycf;

    .line 34
    .line 35
    iput-object p1, p3, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 36
    .line 37
    invoke-virtual {p3}, Lorv;->a()Lorh;

    .line 38
    .line 39
    .line 40
    move-result-object p2

    .line 41
    iput-object p2, p0, Lorg;->d:Lorh;

    .line 42
    .line 43
    sget-object p2, Lory;->b:Ljava/util/concurrent/Callable;

    .line 44
    .line 45
    sget-object p3, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 46
    .line 47
    invoke-interface {p1, p2, v0, v1, p3}, Lycf;->b(Ljava/util/concurrent/Callable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    iput-object p1, p0, Lorg;->c:Lycb;

    .line 52
    .line 53
    iget-object p0, p0, Lorg;->d:Lorh;

    .line 54
    .line 55
    if-eqz p0, :cond_0

    .line 56
    .line 57
    if-eqz p1, :cond_0

    .line 58
    .line 59
    invoke-interface {p0, p1}, Lorh;->c(Lycb;)V

    .line 60
    .line 61
    .line 62
    :cond_0
    return-void
.end method
