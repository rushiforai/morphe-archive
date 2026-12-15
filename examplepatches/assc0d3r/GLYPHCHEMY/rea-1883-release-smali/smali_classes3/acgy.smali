.class final Lacgy;
.super Lachq;
.source "PG"


# instance fields
.field final synthetic a:Lacgz;


# direct methods
.method public constructor <init>(Lacgz;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lacgy;->a:Lacgz;

    .line 5
    .line 6
    iget-object p1, p1, Lacgz;->b:Lacha;

    .line 7
    .line 8
    iget-object p1, p1, Lacha;->f:Labzq;

    .line 9
    .line 10
    invoke-direct {p0, p1}, Lachq;-><init>(Labzq;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    sget v0, Lacso;->a:I

    .line 2
    .line 3
    iget-object v0, p0, Lacgy;->a:Lacgz;

    .line 4
    .line 5
    iget-object v1, v0, Lacgz;->a:Lacdg;

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    :try_start_0
    iget-object v0, v0, Lacgz;->c:Lzwz;

    .line 10
    .line 11
    invoke-virtual {v0}, Lzwz;->j()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :catchall_0
    move-exception v0

    .line 16
    iget-object p0, p0, Lacgy;->a:Lacgz;

    .line 17
    .line 18
    sget-object v1, Lacdg;->c:Lacdg;

    .line 19
    .line 20
    invoke-virtual {v1, v0}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    const-string v1, "Failed to call onReady."

    .line 25
    .line 26
    invoke-virtual {v0, v1}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-virtual {p0, v0}, Lacgz;->b(Lacdg;)V

    .line 31
    .line 32
    .line 33
    :cond_0
    :goto_0
    return-void
.end method
