.class public final synthetic Lbzs;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field public final synthetic a:Lbzv;

.field public final synthetic b:Lbzn;

.field public final synthetic c:Lbzm;

.field public final synthetic d:Lbzq;


# direct methods
.method public synthetic constructor <init>(Lbzv;Lbzn;Lbzm;Lbzq;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lbzs;->a:Lbzv;

    .line 5
    .line 6
    iput-object p2, p0, Lbzs;->b:Lbzn;

    .line 7
    .line 8
    iput-object p3, p0, Lbzs;->c:Lbzm;

    .line 9
    .line 10
    iput-object p4, p0, Lbzs;->d:Lbzq;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    check-cast p1, Lcbw;

    .line 2
    .line 3
    const-string v0, "releaseFence"

    .line 4
    .line 5
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lbzs;->a:Lbzv;

    .line 9
    .line 10
    iget-object v1, v0, Lbzv;->g:Lbzy;

    .line 11
    .line 12
    invoke-virtual {v1}, Lbzy;->d()Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-eqz v2, :cond_0

    .line 17
    .line 18
    iget-object v2, p0, Lbzs;->d:Lbzq;

    .line 19
    .line 20
    new-instance v3, Lbzi;

    .line 21
    .line 22
    const/4 v4, 0x2

    .line 23
    invoke-direct {v3, v2, v4}, Lbzi;-><init>(Ljava/lang/Object;I)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {v1, v3}, Lbzy;->a(Ljava/lang/Runnable;)V

    .line 27
    .line 28
    .line 29
    :cond_0
    iget-object v1, p0, Lbzs;->b:Lbzn;

    .line 30
    .line 31
    iget v0, v0, Lbzv;->c:I

    .line 32
    .line 33
    const/4 v2, 0x1

    .line 34
    if-gt v0, v2, :cond_1

    .line 35
    .line 36
    iget-object v0, v1, Lbzn;->e:Lcbv;

    .line 37
    .line 38
    iget-object v2, v0, Lcbv;->e:Ljava/util/concurrent/locks/ReentrantLock;

    .line 39
    .line 40
    invoke-interface {v2}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 41
    .line 42
    .line 43
    :try_start_0
    iget-boolean v0, v0, Lcbv;->h:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 44
    .line 45
    invoke-interface {v2}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 46
    .line 47
    .line 48
    if-eqz v0, :cond_2

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :catchall_0
    move-exception p0

    .line 52
    invoke-interface {v2}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 53
    .line 54
    .line 55
    throw p0

    .line 56
    :cond_1
    :goto_0
    iget-object p0, p0, Lbzs;->c:Lbzm;

    .line 57
    .line 58
    invoke-virtual {v1, p0, p1}, Lbzn;->b(Lbzm;Lcbw;)V

    .line 59
    .line 60
    .line 61
    :cond_2
    sget-object p0, Lactx;->a:Lactx;

    .line 62
    .line 63
    return-object p0
.end method
