.class public final Labti;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labtv;


# instance fields
.field private final a:Ljava/lang/Object;

.field private final b:Ljava/lang/Object;

.field private final c:Labsp;

.field private volatile d:Leuo;


# direct methods
.method protected constructor <init>(Ljava/lang/Object;Labsp;)V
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
    iput-object v0, p0, Labti;->a:Ljava/lang/Object;

    .line 10
    .line 11
    iput-object p1, p0, Labti;->b:Ljava/lang/Object;

    .line 12
    .line 13
    iput-object p2, p0, Labti;->c:Labsp;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a()Leuo;
    .locals 6

    .line 1
    iget-object v0, p0, Labti;->d:Leuo;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Labti;->a:Ljava/lang/Object;

    .line 6
    .line 7
    monitor-enter v0

    .line 8
    :try_start_0
    iget-object v1, p0, Labti;->d:Leuo;

    .line 9
    .line 10
    if-nez v1, :cond_0

    .line 11
    .line 12
    iget-object v1, p0, Labti;->b:Ljava/lang/Object;

    .line 13
    .line 14
    const-class v2, Labth;

    .line 15
    .line 16
    invoke-static {v1, v2}, Laats;->a(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Labth;

    .line 21
    .line 22
    invoke-interface {v1}, Labth;->a()Leuf;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    iget-object v2, p0, Labti;->c:Labsp;

    .line 27
    .line 28
    iget-object v3, v2, Labsp;->a:Landroid/app/Activity;

    .line 29
    .line 30
    check-cast v3, Labtw;

    .line 31
    .line 32
    invoke-interface {v3}, Labtw;->a()Labtv;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    check-cast v3, Labsy;

    .line 37
    .line 38
    iget-object v3, v3, Labsy;->c:Labtv;

    .line 39
    .line 40
    invoke-interface {v3}, Labtv;->b()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v3

    .line 44
    iput-object v3, v1, Leuf;->a:Labsr;

    .line 45
    .line 46
    iput-object v2, v1, Leuf;->b:Labsp;

    .line 47
    .line 48
    iget-object v2, v1, Leuf;->a:Labsr;

    .line 49
    .line 50
    const-class v3, Labsr;

    .line 51
    .line 52
    invoke-static {v2, v3}, Lzws;->j(Ljava/lang/Object;Ljava/lang/Class;)V

    .line 53
    .line 54
    .line 55
    iget-object v2, v1, Leuf;->b:Labsp;

    .line 56
    .line 57
    const-class v3, Labsp;

    .line 58
    .line 59
    invoke-static {v2, v3}, Lzws;->j(Ljava/lang/Object;Ljava/lang/Class;)V

    .line 60
    .line 61
    .line 62
    new-instance v2, Leuo;

    .line 63
    .line 64
    iget-object v3, v1, Leuf;->c:Leuq;

    .line 65
    .line 66
    iget-object v4, v1, Leuf;->d:Leun;

    .line 67
    .line 68
    iget-object v5, v1, Leuf;->e:Leum;

    .line 69
    .line 70
    iget-object v1, v1, Leuf;->b:Labsp;

    .line 71
    .line 72
    invoke-direct {v2, v3, v4, v5, v1}, Leuo;-><init>(Leuq;Leun;Leum;Labsp;)V

    .line 73
    .line 74
    .line 75
    iput-object v2, p0, Labti;->d:Leuo;

    .line 76
    .line 77
    :cond_0
    monitor-exit v0

    .line 78
    goto :goto_1

    .line 79
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 80
    throw p0

    .line 81
    :catchall_0
    move-exception p0

    .line 82
    goto :goto_0

    .line 83
    :cond_1
    :goto_1
    iget-object p0, p0, Labti;->d:Leuo;

    .line 84
    .line 85
    return-object p0
.end method

.method public final bridge synthetic b()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Labti;->a()Leuo;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
