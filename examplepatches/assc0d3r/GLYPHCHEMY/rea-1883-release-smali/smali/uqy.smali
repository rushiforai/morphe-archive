.class public final Luqy;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Luof;

.field public final b:Lurb;

.field public final c:Ljava/util/concurrent/ScheduledExecutorService;

.field public final d:Luqp;

.field public final e:Lukl;

.field public final f:Ljava/lang/Runnable;

.field public final g:Lucj;


# direct methods
.method public constructor <init>(Lacdp;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Lacdp;->f:Ljava/lang/Object;

    .line 5
    .line 6
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 7
    .line 8
    .line 9
    check-cast v0, Luof;

    .line 10
    .line 11
    iput-object v0, p0, Luqy;->a:Luof;

    .line 12
    .line 13
    iget-object v0, p1, Lacdp;->e:Ljava/lang/Object;

    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Luqy;->b:Lurb;

    .line 19
    .line 20
    iget-object v0, p1, Lacdp;->c:Ljava/lang/Object;

    .line 21
    .line 22
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 23
    .line 24
    .line 25
    check-cast v0, Lucj;

    .line 26
    .line 27
    iput-object v0, p0, Luqy;->g:Lucj;

    .line 28
    .line 29
    iget-object v0, p1, Lacdp;->d:Ljava/lang/Object;

    .line 30
    .line 31
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Luqy;->c:Ljava/util/concurrent/ScheduledExecutorService;

    .line 35
    .line 36
    iget-object v0, p1, Lacdp;->a:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast v0, Luqp;

    .line 39
    .line 40
    iput-object v0, p0, Luqy;->d:Luqp;

    .line 41
    .line 42
    iget-object v0, p1, Lacdp;->g:Ljava/lang/Object;

    .line 43
    .line 44
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 45
    .line 46
    .line 47
    check-cast v0, Lukl;

    .line 48
    .line 49
    iput-object v0, p0, Luqy;->e:Lukl;

    .line 50
    .line 51
    iget-object p1, p1, Lacdp;->b:Ljava/lang/Object;

    .line 52
    .line 53
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 54
    .line 55
    .line 56
    iput-object p1, p0, Luqy;->f:Ljava/lang/Runnable;

    .line 57
    .line 58
    return-void
.end method


# virtual methods
.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Luqy;->e:Lukl;

    .line 2
    .line 3
    invoke-virtual {p0}, Lukl;->toString()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
