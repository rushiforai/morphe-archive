.class final Lobr;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field final a:Ljava/util/Set;

.field b:I

.field c:Z

.field d:Z


# direct methods
.method public constructor <init>(Ljava/util/Set;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lobr;->a:Ljava/util/Set;

    .line 5
    .line 6
    invoke-interface {p1}, Ljava/util/Set;->size()I

    .line 7
    .line 8
    .line 9
    move-result p1

    .line 10
    iput p1, p0, Lobr;->b:I

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method final a(Landroid/util/Printer;)Z
    .locals 2

    .line 1
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Ljava/lang/Thread;->isInterrupted()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    iget-boolean v0, p0, Lobr;->d:Z

    .line 14
    .line 15
    const/4 v1, 0x1

    .line 16
    if-nez v0, :cond_1

    .line 17
    .line 18
    const-string v0, "  Traversal interrupted."

    .line 19
    .line 20
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    iput-boolean v1, p0, Lobr;->d:Z

    .line 24
    .line 25
    :cond_1
    move p0, v1

    .line 26
    :goto_0
    return p0
.end method

.method final b(Landroid/util/Printer;)Z
    .locals 4

    .line 1
    iget v0, p0, Lobr;->b:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const v2, 0xc350

    .line 5
    .line 6
    .line 7
    if-lt v0, v2, :cond_1

    .line 8
    .line 9
    iget-boolean v0, p0, Lobr;->c:Z

    .line 10
    .line 11
    const/4 v3, 0x1

    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    new-array v2, v3, [Ljava/lang/Object;

    .line 19
    .line 20
    aput-object v0, v2, v1

    .line 21
    .line 22
    const-string v0, "  Reached maximum visited file limit (%,d); skipping remaining files."

    .line 23
    .line 24
    invoke-static {p1, v0, v2}, Lobx;->c(Landroid/util/Printer;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    iput-boolean v3, p0, Lobr;->c:Z

    .line 28
    .line 29
    :cond_0
    move v1, v3

    .line 30
    :cond_1
    return v1
.end method
