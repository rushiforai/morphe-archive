.class public final synthetic Lamh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lalh;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lamh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lamh;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final k(Lamm;)V
    .locals 3

    .line 1
    iget v0, p0, Lamh;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_1

    .line 10
    .line 11
    iget-object p0, p0, Lamh;->a:Ljava/lang/Object;

    .line 12
    .line 13
    move-object v0, p0

    .line 14
    check-cast v0, Lane;

    .line 15
    .line 16
    iget-object v0, v0, Lane;->a:Ljava/lang/Object;

    .line 17
    .line 18
    monitor-enter v0

    .line 19
    :try_start_0
    move-object v1, p0

    .line 20
    check-cast v1, Lane;

    .line 21
    .line 22
    iget v1, v1, Lane;->b:I

    .line 23
    .line 24
    add-int/lit8 v1, v1, -0x1

    .line 25
    .line 26
    move-object v2, p0

    .line 27
    check-cast v2, Lane;

    .line 28
    .line 29
    iput v1, v2, Lane;->b:I

    .line 30
    .line 31
    move-object v2, p0

    .line 32
    check-cast v2, Lane;

    .line 33
    .line 34
    iget-boolean v2, v2, Lane;->c:Z

    .line 35
    .line 36
    if-eqz v2, :cond_0

    .line 37
    .line 38
    if-nez v1, :cond_0

    .line 39
    .line 40
    move-object v1, p0

    .line 41
    check-cast v1, Lane;

    .line 42
    .line 43
    invoke-virtual {v1}, Lane;->i()V

    .line 44
    .line 45
    .line 46
    :cond_0
    check-cast p0, Lane;

    .line 47
    .line 48
    iget-object p0, p0, Lane;->e:Lalh;

    .line 49
    .line 50
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 51
    if-eqz p0, :cond_4

    .line 52
    .line 53
    invoke-interface {p0, p1}, Lalh;->k(Lamm;)V

    .line 54
    .line 55
    .line 56
    goto :goto_1

    .line 57
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 58
    throw p0

    .line 59
    :catchall_0
    move-exception p0

    .line 60
    goto :goto_0

    .line 61
    :cond_1
    sget p1, Landroidx/camera/core/ImageProcessingUtil;->a:I

    .line 62
    .line 63
    iget-object p0, p0, Lamh;->a:Ljava/lang/Object;

    .line 64
    .line 65
    invoke-interface {p0}, Lamm;->close()V

    .line 66
    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_2
    iget-object p0, p0, Lamh;->a:Ljava/lang/Object;

    .line 70
    .line 71
    check-cast p0, Lalv;

    .line 72
    .line 73
    iget-object p0, p0, Lalv;->b:Ljava/lang/ref/WeakReference;

    .line 74
    .line 75
    invoke-virtual {p0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    check-cast p0, Lalw;

    .line 80
    .line 81
    if-eqz p0, :cond_4

    .line 82
    .line 83
    new-instance p1, Lms;

    .line 84
    .line 85
    const/16 v0, 0xf

    .line 86
    .line 87
    invoke-direct {p1, p0, v0}, Lms;-><init>(Ljava/lang/Object;I)V

    .line 88
    .line 89
    .line 90
    iget-object p0, p0, Lalw;->n:Ljava/util/concurrent/Executor;

    .line 91
    .line 92
    invoke-interface {p0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 93
    .line 94
    .line 95
    goto :goto_1

    .line 96
    :cond_3
    sget p1, Landroidx/camera/core/ImageProcessingUtil;->a:I

    .line 97
    .line 98
    iget-object p0, p0, Lamh;->a:Ljava/lang/Object;

    .line 99
    .line 100
    invoke-interface {p0}, Lamm;->close()V

    .line 101
    .line 102
    .line 103
    :cond_4
    :goto_1
    return-void
.end method
