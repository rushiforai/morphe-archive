.class public final Laatt;
.super Laatu;
.source "PG"


# instance fields
.field public final a:F

.field private final e:Ljava/util/List;


# direct methods
.method public constructor <init>(Laauc;F)V
    .locals 4

    .line 1
    iget-object v0, p1, Laauc;->a:Ljava/lang/String;

    .line 2
    .line 3
    iget-object v1, p1, Laauc;->b:Landroid/graphics/Rect;

    .line 4
    .line 5
    iget-object v2, p1, Laauc;->c:Ljava/util/List;

    .line 6
    .line 7
    iget-object v3, p1, Laauc;->d:Ljava/lang/String;

    .line 8
    .line 9
    invoke-direct {p0, v0, v1, v2, v3}, Laatu;-><init>(Ljava/lang/String;Landroid/graphics/Rect;Ljava/util/List;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    iget-object p1, p1, Laauc;->e:Ljava/util/List;

    .line 13
    .line 14
    new-instance v0, Lvnj;

    .line 15
    .line 16
    const/16 v1, 0xd

    .line 17
    .line 18
    invoke-direct {v0, v1}, Lvnj;-><init>(I)V

    .line 19
    .line 20
    .line 21
    invoke-static {p1, v0}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    iput-object p1, p0, Laatt;->e:Ljava/util/List;

    .line 26
    .line 27
    iput p2, p0, Laatt;->a:F

    .line 28
    .line 29
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Landroid/graphics/Rect;Ljava/util/List;Ljava/lang/String;Ljava/util/List;F)V
    .locals 0

    .line 30
    invoke-direct {p0, p1, p2, p3, p4}, Laatu;-><init>(Ljava/lang/String;Landroid/graphics/Rect;Ljava/util/List;Ljava/lang/String;)V

    iput-object p5, p0, Laatt;->e:Ljava/util/List;

    iput p6, p0, Laatt;->a:F

    return-void
.end method


# virtual methods
.method public final declared-synchronized a()Ljava/util/List;
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Laatt;->e:Ljava/util/List;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    return-object v0

    .line 6
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 7
    throw v0

    .line 8
    :catchall_0
    move-exception v0

    .line 9
    goto :goto_0
.end method
