.class public final Lvfk;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static d:Z


# instance fields
.field public final a:I

.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Llkg;ILljl;)V
    .locals 0

    .line 18
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvfk;->c:Ljava/lang/Object;

    iput p2, p0, Lvfk;->a:I

    iput-object p3, p0, Lvfk;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lwsj;)V
    .locals 2

    .line 1
    new-instance v0, Lpuu;

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lpuu;-><init>(I)V

    .line 6
    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Lvfk;->b:Ljava/lang/Object;

    .line 12
    .line 13
    iput v1, p0, Lvfk;->a:I

    .line 14
    .line 15
    iput-object v0, p0, Lvfk;->c:Ljava/lang/Object;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 10

    .line 1
    const-class v1, Lvfk;

    .line 2
    .line 3
    monitor-enter v1

    .line 4
    :try_start_0
    sget-boolean v0, Lvfk;->d:Z

    .line 5
    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    new-instance v4, Lutr;

    .line 9
    .line 10
    const/16 v0, 0xa

    .line 11
    .line 12
    invoke-direct {v4, p0, v0}, Lutr;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    iget v0, p0, Lvfk;->a:I

    .line 16
    .line 17
    int-to-long v6, v0

    .line 18
    sget-object v8, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;

    .line 19
    .line 20
    iget-object v0, p0, Lvfk;->b:Ljava/lang/Object;

    .line 21
    .line 22
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    move-object v5, v0

    .line 27
    check-cast v5, Lycf;

    .line 28
    .line 29
    new-instance v2, Lum;

    .line 30
    .line 31
    const/4 v9, 0x6

    .line 32
    move-object v3, p0

    .line 33
    invoke-direct/range {v2 .. v9}, Lum;-><init>(Lvfk;Ljava/lang/Runnable;Lycf;JLjava/util/concurrent/TimeUnit;I)V

    .line 34
    .line 35
    .line 36
    invoke-interface {v5, v2, v6, v7, v8}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    new-instance v0, Lqvl;

    .line 41
    .line 42
    const/16 v2, 0x12

    .line 43
    .line 44
    invoke-direct {v0, p0, v2}, Lqvl;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    sget-object v2, Lyav;->a:Lyav;

    .line 48
    .line 49
    invoke-interface {p0, v0, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 50
    .line 51
    .line 52
    const/4 p0, 0x1

    .line 53
    sput-boolean p0, Lvfk;->d:Z

    .line 54
    .line 55
    :cond_0
    monitor-exit v1

    .line 56
    return-void

    .line 57
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 58
    throw p0

    .line 59
    :catchall_0
    move-exception v0

    .line 60
    move-object p0, v0

    .line 61
    goto :goto_0
.end method
