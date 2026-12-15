.class final Lacgv;
.super Lachq;
.source "PG"


# instance fields
.field final synthetic a:Lacca;

.field final synthetic b:Lacgz;


# direct methods
.method public constructor <init>(Lacgz;Lacca;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lacgv;->a:Lacca;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lacgv;->b:Lacgz;

    .line 7
    .line 8
    iget-object p1, p1, Lacgz;->b:Lacha;

    .line 9
    .line 10
    iget-object p1, p1, Lacha;->f:Labzq;

    .line 11
    .line 12
    invoke-direct {p0, p1}, Lachq;-><init>(Labzq;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    sget v0, Lacso;->a:I

    .line 2
    .line 3
    iget-object v0, p0, Lacgv;->b:Lacgz;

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
    iget-object v1, p0, Lacgv;->a:Lacca;

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Lzwz;->h(Lacca;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :catchall_0
    move-exception v0

    .line 18
    iget-object p0, p0, Lacgv;->b:Lacgz;

    .line 19
    .line 20
    sget-object v1, Lacdg;->c:Lacdg;

    .line 21
    .line 22
    invoke-virtual {v1, v0}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    const-string v1, "Failed to read headers"

    .line 27
    .line 28
    invoke-virtual {v0, v1}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    invoke-virtual {p0, v0}, Lacgz;->b(Lacdg;)V

    .line 33
    .line 34
    .line 35
    :cond_0
    :goto_0
    return-void
.end method
