.class public final Lrmp;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:I

.field private final b:Lacxw;

.field private c:Z

.field private d:Lkvy;

.field private final e:Lkvz;


# direct methods
.method public constructor <init>(Lkvz;ILacxw;)V
    .locals 1

    .line 1
    const-string v0, "remoteSuperIconUi"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lrmp;->e:Lkvz;

    .line 10
    .line 11
    iput p2, p0, Lrmp;->a:I

    .line 12
    .line 13
    iput-object p3, p0, Lrmp;->b:Lacxw;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final declared-synchronized a()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x1

    .line 3
    :try_start_0
    iput-boolean v0, p0, Lrmp;->c:Z

    .line 4
    .line 5
    iget-object v0, p0, Lrmp;->d:Lkvy;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0}, Lkvy;->b()Lyld;

    .line 10
    .line 11
    .line 12
    :cond_0
    const/4 v0, 0x0

    .line 13
    iput-object v0, p0, Lrmp;->d:Lkvy;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    .line 15
    monitor-exit p0

    .line 16
    return-void

    .line 17
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 18
    throw v0

    .line 19
    :catchall_0
    move-exception v0

    .line 20
    goto :goto_0
.end method

.method public final b(I)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lrmp;->a()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lrmp;->b:Lacxw;

    .line 5
    .line 6
    iget-object p0, p0, Lrmp;->e:Lkvz;

    .line 7
    .line 8
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-interface {v0, p0, p1}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final declared-synchronized c(Lyld;)V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lrmp;->c:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    monitor-exit p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    :try_start_1
    new-instance v0, Lkvy;

    .line 9
    .line 10
    invoke-direct {v0, p1}, Lkvy;-><init>(Lyld;)V

    .line 11
    .line 12
    .line 13
    iget-object p1, p0, Lrmp;->d:Lkvy;

    .line 14
    .line 15
    if-eqz p1, :cond_1

    .line 16
    .line 17
    invoke-virtual {p1}, Lkvy;->b()Lyld;

    .line 18
    .line 19
    .line 20
    :cond_1
    iput-object v0, p0, Lrmp;->d:Lkvy;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 21
    .line 22
    :try_start_2
    iget-object p1, p0, Lrmp;->e:Lkvz;

    .line 23
    .line 24
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    invoke-static {v1, v0}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 29
    .line 30
    .line 31
    const/4 v2, 0x1

    .line 32
    invoke-virtual {p1, v2, v1}, Lemk;->D(ILandroid/os/Parcel;)V
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 33
    .line 34
    .line 35
    monitor-exit p0

    .line 36
    :goto_0
    return-void

    .line 37
    :catch_0
    move-exception p1

    .line 38
    :try_start_3
    invoke-virtual {v0}, Lkvy;->b()Lyld;

    .line 39
    .line 40
    .line 41
    iget-object v1, p0, Lrmp;->d:Lkvy;

    .line 42
    .line 43
    if-ne v1, v0, :cond_2

    .line 44
    .line 45
    const/4 v0, 0x0

    .line 46
    iput-object v0, p0, Lrmp;->d:Lkvy;

    .line 47
    .line 48
    :cond_2
    throw p1

    .line 49
    :goto_1
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 50
    throw p1

    .line 51
    :catchall_0
    move-exception p1

    .line 52
    goto :goto_1
.end method
