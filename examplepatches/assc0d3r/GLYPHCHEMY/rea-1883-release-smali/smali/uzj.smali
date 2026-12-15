.class final Luzj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Luun;


# instance fields
.field final synthetic a:Lycf;

.field final synthetic b:Luzl;


# direct methods
.method public constructor <init>(Luzl;Lycf;)V
    .locals 0

    .line 1
    iput-object p2, p0, Luzj;->a:Lycf;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luzj;->b:Luzl;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final g(Lusg;)V
    .locals 4

    .line 1
    iget-object v0, p0, Luzj;->b:Luzl;

    .line 2
    .line 3
    iget-object v1, v0, Luzl;->d:Luzk;

    .line 4
    .line 5
    const/4 v2, 0x3

    .line 6
    iget-object v3, p1, Lusg;->a:Ljava/lang/String;

    .line 7
    .line 8
    invoke-interface {v1, v2, v3}, Luzk;->a(ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0}, Luzl;->a()V

    .line 12
    .line 13
    .line 14
    new-instance v1, Luzi;

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    invoke-direct {v1, p0, p1, v2}, Luzi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 18
    .line 19
    .line 20
    iget-object p0, p0, Luzj;->a:Lycf;

    .line 21
    .line 22
    const-wide/16 v2, 0x8

    .line 23
    .line 24
    sget-object p1, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 25
    .line 26
    invoke-interface {p0, v1, v2, v3, p1}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    iput-object p0, v0, Luzl;->f:Ljava/util/concurrent/ScheduledFuture;

    .line 31
    .line 32
    return-void
.end method

.method public final j(Lusg;)V
    .locals 4

    .line 1
    iget-object v0, p0, Luzj;->b:Luzl;

    .line 2
    .line 3
    iget-object v1, v0, Luzl;->d:Luzk;

    .line 4
    .line 5
    const/4 v2, 0x4

    .line 6
    iget-object v3, p1, Lusg;->a:Ljava/lang/String;

    .line 7
    .line 8
    invoke-interface {v1, v2, v3}, Luzk;->a(ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0}, Luzl;->a()V

    .line 12
    .line 13
    .line 14
    new-instance v1, Luzi;

    .line 15
    .line 16
    const/4 v2, 0x2

    .line 17
    invoke-direct {v1, p0, p1, v2}, Luzi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 18
    .line 19
    .line 20
    iget-object p0, p0, Luzj;->a:Lycf;

    .line 21
    .line 22
    const-wide/16 v2, 0xa

    .line 23
    .line 24
    sget-object p1, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 25
    .line 26
    invoke-interface {p0, v1, v2, v3, p1}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    iput-object p0, v0, Luzl;->e:Ljava/util/concurrent/ScheduledFuture;

    .line 31
    .line 32
    return-void
.end method
