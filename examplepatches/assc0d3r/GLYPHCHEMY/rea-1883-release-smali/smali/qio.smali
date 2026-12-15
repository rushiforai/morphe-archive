.class public final synthetic Lqio;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/CharSequence;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/CharSequence;II)V
    .locals 0

    .line 1
    iput p4, p0, Lqio;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lqio;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lqio;->c:Ljava/lang/CharSequence;

    .line 9
    .line 10
    iput p3, p0, Lqio;->a:I

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 4

    .line 1
    iget v0, p0, Lqio;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget v0, p0, Lqio;->a:I

    .line 6
    .line 7
    iget-object v1, p0, Lqio;->c:Ljava/lang/CharSequence;

    .line 8
    .line 9
    iget-object p0, p0, Lqio;->b:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Lpaq;

    .line 12
    .line 13
    iget-object p0, p0, Lpaq;->a:Lpac;

    .line 14
    .line 15
    invoke-interface {p0, v1, v0}, Lpac;->d(Ljava/lang/CharSequence;I)V

    .line 16
    .line 17
    .line 18
    goto :goto_1

    .line 19
    :cond_0
    iget-object v0, p0, Lqio;->b:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast v0, Lqip;

    .line 22
    .line 23
    iget-object v0, v0, Lqip;->e:Llgt;

    .line 24
    .line 25
    iget-object v1, v0, Llgt;->d:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 26
    .line 27
    invoke-virtual {v1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    invoke-virtual {v2}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;->lock()V

    .line 32
    .line 33
    .line 34
    iget-object v2, p0, Lqio;->c:Ljava/lang/CharSequence;

    .line 35
    .line 36
    :try_start_0
    iget-object v3, v0, Llgt;->i:Ljava/util/Map;

    .line 37
    .line 38
    invoke-interface {v3, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    check-cast v3, Llgj;

    .line 43
    .line 44
    if-nez v3, :cond_1

    .line 45
    .line 46
    new-instance v1, Lnxt;

    .line 47
    .line 48
    const/4 v3, 0x1

    .line 49
    invoke-direct {v1, v0, v2, v3}, Lnxt;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 50
    .line 51
    .line 52
    check-cast v2, Ljava/lang/String;

    .line 53
    .line 54
    invoke-virtual {v0, v2, v1}, Llgt;->b(Ljava/lang/String;Lwsj;)Llgj;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    move-object v3, v1

    .line 59
    check-cast v3, Llgp;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 60
    .line 61
    iget-object v0, v0, Llgt;->d:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 62
    .line 63
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    goto :goto_0

    .line 68
    :cond_1
    invoke-virtual {v1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    :goto_0
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;->unlock()V

    .line 73
    .line 74
    .line 75
    iget p0, p0, Lqio;->a:I

    .line 76
    .line 77
    check-cast v3, Llgp;

    .line 78
    .line 79
    int-to-long v0, p0

    .line 80
    sget-object p0, Llgt;->b:Llgo;

    .line 81
    .line 82
    invoke-virtual {v3, v0, v1, p0}, Llgj;->a(JLlgo;)V

    .line 83
    .line 84
    .line 85
    :goto_1
    return-void

    .line 86
    :catchall_0
    move-exception p0

    .line 87
    iget-object v0, v0, Llgt;->d:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 88
    .line 89
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;->unlock()V

    .line 94
    .line 95
    .line 96
    throw p0
.end method
