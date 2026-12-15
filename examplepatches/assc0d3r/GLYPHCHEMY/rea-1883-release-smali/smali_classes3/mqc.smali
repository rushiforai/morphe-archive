.class public final Lmqc;
.super Lzwz;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public b:Lmqb;

.field public c:Z

.field public final d:Luzw;


# direct methods
.method public constructor <init>(Luzw;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0}, Lzwz;-><init>([B)V

    .line 3
    .line 4
    .line 5
    new-instance v0, Ljava/lang/Object;

    .line 6
    .line 7
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lmqc;->a:Ljava/lang/Object;

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-boolean v0, p0, Lmqc;->c:Z

    .line 14
    .line 15
    iput-object p1, p0, Lmqc;->d:Luzw;

    .line 16
    .line 17
    const-string p0, "application/grpc"

    .line 18
    .line 19
    invoke-static {p0}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-nez v0, :cond_0

    .line 24
    .line 25
    iput-object p0, p1, Luzw;->k:Ljava/lang/String;

    .line 26
    .line 27
    :cond_0
    return-void
.end method


# virtual methods
.method public final c(Labze;)Labzf;
    .locals 2

    .line 1
    iget-object p1, p0, Lmqc;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter p1

    .line 4
    :try_start_0
    iget-object v0, p0, Lmqc;->b:Lmqb;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    new-instance v0, Labzf;

    .line 9
    .line 10
    invoke-direct {v0, p0}, Labzf;-><init>(Lmqc;)V

    .line 11
    .line 12
    .line 13
    monitor-exit p1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    new-instance v0, Lmqb;

    .line 16
    .line 17
    iget-object v1, p0, Lmqc;->d:Luzw;

    .line 18
    .line 19
    invoke-direct {v0, v1}, Lmqb;-><init>(Luzw;)V

    .line 20
    .line 21
    .line 22
    iput-object v0, p0, Lmqc;->b:Lmqb;

    .line 23
    .line 24
    monitor-exit p1

    .line 25
    :goto_0
    return-object v0

    .line 26
    :goto_1
    monitor-exit p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 27
    throw p0

    .line 28
    :catchall_0
    move-exception p0

    .line 29
    goto :goto_1
.end method
