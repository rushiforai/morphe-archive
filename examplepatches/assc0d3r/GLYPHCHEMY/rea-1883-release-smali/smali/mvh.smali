.class public final Lmvh;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:[Lmvd;

.field private final b:[I

.field private final c:Ljava/lang/String;

.field private d:I


# direct methods
.method public constructor <init>(ILjava/lang/String;Llhc;)V
    .locals 0

    .line 18
    filled-new-array {p1}, [I

    move-result-object p1

    invoke-direct {p0, p1, p2, p3}, Lmvh;-><init>([ILjava/lang/String;Llhc;)V

    return-void
.end method

.method public constructor <init>([ILjava/lang/String;Llhc;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput v0, p0, Lmvh;->d:I

    .line 6
    .line 7
    iput-object p1, p0, Lmvh;->b:[I

    .line 8
    .line 9
    iput-object p2, p0, Lmvh;->c:Ljava/lang/String;

    .line 10
    .line 11
    iget-object p1, p3, Llhc;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p1, [Lmvd;

    .line 14
    .line 15
    iput-object p1, p0, Lmvh;->a:[Lmvd;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final declared-synchronized a(Z)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x1

    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    :try_start_0
    invoke-virtual {p0, v0}, Lmvh;->b(I)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iput v0, p0, Lmvh;->d:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 10
    .line 11
    :goto_0
    monitor-exit p0

    .line 12
    return-void

    .line 13
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 14
    throw p1

    .line 15
    :catchall_0
    move-exception p1

    .line 16
    goto :goto_1
.end method

.method public final declared-synchronized b(I)V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget v0, p0, Lmvh;->d:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    if-ne v0, p1, :cond_0

    .line 5
    .line 6
    monitor-exit p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    :try_start_1
    iput p1, p0, Lmvh;->d:I

    .line 9
    .line 10
    iget-object v0, p0, Lmvh;->a:[Lmvd;

    .line 11
    .line 12
    add-int/lit8 v1, p1, -0x1

    .line 13
    .line 14
    if-eqz p1, :cond_2

    .line 15
    .line 16
    aget-object p1, v0, v1

    .line 17
    .line 18
    if-eqz p1, :cond_1

    .line 19
    .line 20
    iget-object v0, p0, Lmvh;->b:[I

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    invoke-static {p1, v1, v0}, Lmvp;->c(Lmvd;Z[I)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 24
    .line 25
    .line 26
    monitor-exit p0

    .line 27
    goto :goto_0

    .line 28
    :cond_1
    :try_start_2
    iget-object p1, p0, Lmvh;->c:Ljava/lang/String;

    .line 29
    .line 30
    iget-object v0, p0, Lmvh;->b:[I

    .line 31
    .line 32
    invoke-static {p1, v0}, Lmvr;->c(Ljava/lang/String;[I)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 33
    .line 34
    .line 35
    monitor-exit p0

    .line 36
    :goto_0
    return-void

    .line 37
    :cond_2
    const/4 p1, 0x0

    .line 38
    :try_start_3
    throw p1

    .line 39
    :goto_1
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 40
    throw p1

    .line 41
    :catchall_0
    move-exception p1

    .line 42
    goto :goto_1
.end method
