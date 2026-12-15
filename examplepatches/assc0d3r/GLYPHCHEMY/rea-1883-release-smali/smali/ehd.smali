.class public final Lehd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lehe;


# instance fields
.field final synthetic a:Lehe;

.field private volatile b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lehe;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lehd;->a:Lehe;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 1

    .line 1
    iget-object v0, p0, Lehd;->b:Ljava/lang/Object;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    monitor-enter p0

    .line 6
    :try_start_0
    iget-object v0, p0, Lehd;->b:Ljava/lang/Object;

    .line 7
    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Lehd;->a:Lehe;

    .line 11
    .line 12
    invoke-interface {v0}, Lehe;->a()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    invoke-static {v0}, Ldtk;->q(Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Lehd;->b:Ljava/lang/Object;

    .line 20
    .line 21
    :cond_0
    monitor-exit p0

    .line 22
    goto :goto_1

    .line 23
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    throw v0

    .line 25
    :catchall_0
    move-exception v0

    .line 26
    goto :goto_0

    .line 27
    :cond_1
    :goto_1
    iget-object p0, p0, Lehd;->b:Ljava/lang/Object;

    .line 28
    .line 29
    return-object p0
.end method
