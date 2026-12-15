.class final Lqjg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqib;


# instance fields
.field private final a:Lqjf;

.field private final b:Lmph;

.field private final c:Lqif;

.field private final d:J

.field private e:Lrxm;

.field private volatile f:Lj$/time/Duration;


# direct methods
.method public constructor <init>(Lqif;Lqjf;Lmph;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lqjg;->f:Lj$/time/Duration;

    .line 6
    .line 7
    iput-object p1, p0, Lqjg;->c:Lqif;

    .line 8
    .line 9
    iput-object p2, p0, Lqjg;->a:Lqjf;

    .line 10
    .line 11
    iput-object p3, p0, Lqjg;->b:Lmph;

    .line 12
    .line 13
    invoke-interface {p3}, Lmph;->d()Lj$/time/Duration;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    invoke-virtual {p2}, Lj$/time/Duration;->toMillis()J

    .line 18
    .line 19
    .line 20
    move-result-wide p2

    .line 21
    iput-wide p2, p0, Lqjg;->d:J

    .line 22
    .line 23
    invoke-interface {p1}, Lqif;->c()I

    .line 24
    .line 25
    .line 26
    move-result p2

    .line 27
    const/4 p3, 0x2

    .line 28
    if-ne p2, p3, :cond_0

    .line 29
    .line 30
    invoke-interface {p1}, Lqif;->b()Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    invoke-static {p0}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    invoke-static {p1, p0}, Lrxk;->b(Ljava/lang/String;I)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    invoke-interface {p1}, Lqif;->c()I

    .line 43
    .line 44
    .line 45
    :goto_0
    return-void
.end method


# virtual methods
.method public final a()Lj$/time/Duration;
    .locals 0

    .line 1
    iget-object p0, p0, Lqjg;->f:Lj$/time/Duration;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b()V
    .locals 1

    .line 1
    iget-object v0, p0, Lqjg;->c:Lqif;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lqjg;->c(Lqif;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(Lqif;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lqjg;->b:Lmph;

    .line 2
    .line 3
    invoke-interface {v0}, Lmph;->d()Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 8
    .line 9
    .line 10
    move-result-wide v0

    .line 11
    iget-wide v2, p0, Lqjg;->d:J

    .line 12
    .line 13
    sub-long/2addr v0, v2

    .line 14
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    iput-object v0, p0, Lqjg;->f:Lj$/time/Duration;

    .line 19
    .line 20
    iget-object v1, p0, Lqjg;->c:Lqif;

    .line 21
    .line 22
    invoke-interface {v1}, Lqif;->c()I

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    const/4 v3, 0x2

    .line 27
    if-ne v2, v3, :cond_0

    .line 28
    .line 29
    invoke-interface {v1}, Lqif;->b()Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    invoke-static {p0}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    invoke-static {v1, v2}, Lrxk;->c(Ljava/lang/String;I)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    invoke-interface {v1}, Lqif;->c()I

    .line 42
    .line 43
    .line 44
    :goto_0
    iget-object p0, p0, Lqjg;->a:Lqjf;

    .line 45
    .line 46
    invoke-static {v0}, Lqjf;->z(Lj$/time/Duration;)Z

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    if-eqz v1, :cond_1

    .line 51
    .line 52
    invoke-virtual {p0, p1, v0}, Lqjf;->u(Lqif;Lj$/time/Duration;)V

    .line 53
    .line 54
    .line 55
    :cond_1
    return-void
.end method
