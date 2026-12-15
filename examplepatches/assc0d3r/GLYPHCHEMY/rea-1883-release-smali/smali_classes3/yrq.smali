.class public final synthetic Lyrq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lxhr;Lxhq;I)V
    .locals 0

    .line 1
    iput p3, p0, Lyrq;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lyrq;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lyrq;->b:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public synthetic constructor <init>(Lysd;Lyuk;I)V
    .locals 0

    .line 14
    iput p3, p0, Lyrq;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lyrq;->a:Ljava/lang/Object;

    iput-object p2, p0, Lyrq;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 3

    .line 1
    iget v0, p0, Lyrq;->$cid:I

    .line 2
    .line 3
    iget-object v1, p0, Lyrq;->a:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lyrq;->b:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast p0, Lxhr;

    .line 10
    .line 11
    iget-object p0, p0, Lxhr;->a:Lj$/util/concurrent/ConcurrentHashMap;

    .line 12
    .line 13
    invoke-virtual {p0, v1}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    move-object v0, v1

    .line 18
    check-cast v0, Lysd;

    .line 19
    .line 20
    iget-object v0, v0, Lysd;->b:Lyuk;

    .line 21
    .line 22
    iget-object p0, p0, Lyrq;->b:Ljava/lang/Object;

    .line 23
    .line 24
    sget-object v2, Lysd;->a:Lyuk;

    .line 25
    .line 26
    if-ne v0, v2, :cond_1

    .line 27
    .line 28
    monitor-enter v1

    .line 29
    :try_start_0
    move-object v0, v1

    .line 30
    check-cast v0, Lysd;

    .line 31
    .line 32
    iput-object p0, v0, Lysd;->b:Lyuk;

    .line 33
    .line 34
    monitor-exit v1

    .line 35
    :goto_0
    return-void

    .line 36
    :goto_1
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 37
    throw p0

    .line 38
    :catchall_0
    move-exception p0

    .line 39
    goto :goto_1

    .line 40
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    const-string v0, "provide() can be called only once."

    .line 43
    .line 44
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw p0
.end method
