.class public final Lgyt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;
.implements Lqhs;


# annotations
.annotation runtime Ljava/lang/Deprecated;
.end annotation


# instance fields
.field public final a:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private final b:Lqhs;

.field private final c:Lqzm;

.field private final d:Lqzl;


# direct methods
.method public constructor <init>(Lqhs;Lqzm;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgyt;->b:Lqhs;

    .line 5
    .line 6
    iput-object p2, p0, Lgyt;->c:Lqzm;

    .line 7
    .line 8
    new-instance p1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    const v1, 0x7f140976

    .line 12
    .line 13
    .line 14
    invoke-virtual {p2, v1, v0}, Lcgm;->x(IZ)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    invoke-direct {p1, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 19
    .line 20
    .line 21
    iput-object p1, p0, Lgyt;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 22
    .line 23
    new-instance p1, Lfhm;

    .line 24
    .line 25
    const/4 v0, 0x4

    .line 26
    invoke-direct {p1, p0, v0}, Lfhm;-><init>(Ljava/lang/Object;I)V

    .line 27
    .line 28
    .line 29
    iput-object p1, p0, Lgyt;->d:Lqzl;

    .line 30
    .line 31
    invoke-virtual {p2, p1, v1}, Lqzm;->Z(Lqzl;I)V

    .line 32
    .line 33
    .line 34
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 0

    .line 1
    iget-object p0, p0, Lgyt;->b:Lqhs;

    .line 2
    .line 3
    invoke-interface {p0}, Lqhs;->a()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final b(Ljava/lang/String;Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Lgyt;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lgyt;->b:Lqhs;

    .line 10
    .line 11
    invoke-interface {p0, p1, p2}, Lqhs;->b(Ljava/lang/String;Z)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final c(Ljava/lang/String;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lgyt;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lgyt;->b:Lqhs;

    .line 10
    .line 11
    invoke-interface {p0, p1}, Lqhs;->c(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Lgyt;->c:Lqzm;

    .line 2
    .line 3
    iget-object p0, p0, Lgyt;->d:Lqzl;

    .line 4
    .line 5
    invoke-virtual {v0, p0}, Lqzm;->ag(Lqzl;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final d(Ljava/lang/String;I)V
    .locals 1

    .line 1
    iget-object v0, p0, Lgyt;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lgyt;->b:Lqhs;

    .line 10
    .line 11
    invoke-interface {p0, p1, p2}, Lqhs;->d(Ljava/lang/String;I)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final e(Ljava/lang/String;J)V
    .locals 1

    .line 1
    iget-object v0, p0, Lgyt;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lgyt;->b:Lqhs;

    .line 10
    .line 11
    invoke-interface {p0, p1, p2, p3}, Lqhs;->e(Ljava/lang/String;J)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final f(Lxqz;IJJ)V
    .locals 1

    .line 1
    iget-object v0, p0, Lgyt;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lgyt;->b:Lqhs;

    .line 10
    .line 11
    invoke-interface/range {p0 .. p6}, Lqhs;->f(Lxqz;IJJ)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final g(Laayi;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lgyt;->b:Lqhs;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lqhs;->g(Laayi;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
