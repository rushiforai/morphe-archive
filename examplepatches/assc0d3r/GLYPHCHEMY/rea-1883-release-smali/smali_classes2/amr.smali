.class final Lamr;
.super Laki;
.source "PG"


# instance fields
.field final synthetic a:Lams;


# direct methods
.method public constructor <init>(Lams;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lamr;->a:Lams;

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    invoke-direct {p0, p1}, Laki;-><init>([B)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final a(ILapp;)V
    .locals 4

    .line 1
    iget-object p0, p0, Lamr;->a:Lams;

    .line 2
    .line 3
    iget-object p1, p0, Lams;->a:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter p1

    .line 6
    :try_start_0
    iget-boolean v0, p0, Lams;->c:Z

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    monitor-exit p1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object v0, p0, Lams;->e:Landroid/util/LongSparseArray;

    .line 13
    .line 14
    invoke-interface {p2}, Lapp;->a()J

    .line 15
    .line 16
    .line 17
    move-result-wide v1

    .line 18
    new-instance v3, Lavg;

    .line 19
    .line 20
    invoke-direct {v3, p2}, Lavg;-><init>(Lapp;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0, v1, v2, v3}, Landroid/util/LongSparseArray;->put(JLjava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0}, Lams;->m()V

    .line 27
    .line 28
    .line 29
    monitor-exit p1

    .line 30
    :goto_0
    return-void

    .line 31
    :goto_1
    monitor-exit p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 32
    throw p0

    .line 33
    :catchall_0
    move-exception p0

    .line 34
    goto :goto_1
.end method
