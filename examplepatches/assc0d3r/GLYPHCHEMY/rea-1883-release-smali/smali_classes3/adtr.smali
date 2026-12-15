.class public final Ladtr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laeao;


# instance fields
.field final synthetic a:Ladzi;

.field final synthetic b:Ladzh;

.field final synthetic c:Ladrw;

.field private d:Z


# direct methods
.method public constructor <init>(Ladzi;Ladrw;Ladzh;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ladtr;->a:Ladzi;

    .line 2
    .line 3
    iput-object p2, p0, Ladtr;->c:Ladrw;

    .line 4
    .line 5
    iput-object p3, p0, Ladtr;->b:Ladzh;

    .line 6
    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final b(Ladzg;J)J
    .locals 6

    .line 1
    const/4 p2, 0x1

    .line 2
    :try_start_0
    iget-object p3, p0, Ladtr;->a:Ladzi;

    .line 3
    .line 4
    const-wide/16 v0, 0x2000

    .line 5
    .line 6
    invoke-interface {p3, p1, v0, v1}, Ladzi;->b(Ladzg;J)J

    .line 7
    .line 8
    .line 9
    move-result-wide v4
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 10
    const-wide/16 v0, -0x1

    .line 11
    .line 12
    cmp-long p3, v4, v0

    .line 13
    .line 14
    if-nez p3, :cond_1

    .line 15
    .line 16
    iget-boolean p1, p0, Ladtr;->d:Z

    .line 17
    .line 18
    if-nez p1, :cond_0

    .line 19
    .line 20
    iput-boolean p2, p0, Ladtr;->d:Z

    .line 21
    .line 22
    iget-object p0, p0, Ladtr;->b:Ladzh;

    .line 23
    .line 24
    invoke-interface {p0}, Ladzh;->close()V

    .line 25
    .line 26
    .line 27
    :cond_0
    move-wide v4, v0

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    iget-object p0, p0, Ladtr;->b:Ladzh;

    .line 30
    .line 31
    iget-wide p2, p1, Ladzg;->b:J

    .line 32
    .line 33
    sub-long v2, p2, v4

    .line 34
    .line 35
    move-object p2, p0

    .line 36
    check-cast p2, Laeag;

    .line 37
    .line 38
    iget-object v1, p2, Laeag;->b:Ladzg;

    .line 39
    .line 40
    move-object v0, p1

    .line 41
    invoke-virtual/range {v0 .. v5}, Ladzg;->G(Ladzg;JJ)V

    .line 42
    .line 43
    .line 44
    invoke-interface {p0}, Ladzh;->U()V

    .line 45
    .line 46
    .line 47
    :goto_0
    return-wide v4

    .line 48
    :catch_0
    move-exception v0

    .line 49
    move-object p1, v0

    .line 50
    iget-boolean p3, p0, Ladtr;->d:Z

    .line 51
    .line 52
    if-nez p3, :cond_2

    .line 53
    .line 54
    iput-boolean p2, p0, Ladtr;->d:Z

    .line 55
    .line 56
    iget-object p0, p0, Ladtr;->c:Ladrw;

    .line 57
    .line 58
    invoke-virtual {p0}, Ladrw;->a()V

    .line 59
    .line 60
    .line 61
    :cond_2
    throw p1
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Ladtr;->d:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 6
    .line 7
    invoke-static {p0, v0}, Ladtq;->n(Laeao;Ljava/util/concurrent/TimeUnit;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    iput-boolean v0, p0, Ladtr;->d:Z

    .line 15
    .line 16
    iget-object v0, p0, Ladtr;->c:Ladrw;

    .line 17
    .line 18
    invoke-virtual {v0}, Ladrw;->a()V

    .line 19
    .line 20
    .line 21
    :cond_0
    iget-object p0, p0, Ladtr;->a:Ladzi;

    .line 22
    .line 23
    invoke-interface {p0}, Ladzi;->close()V

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method public final jV()Laeaq;
    .locals 0

    .line 1
    iget-object p0, p0, Ladtr;->a:Ladzi;

    .line 2
    .line 3
    invoke-interface {p0}, Ladzi;->jV()Laeaq;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
