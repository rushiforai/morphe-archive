.class public final synthetic Ltyg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Ltyt;

.field public final synthetic b:J

.field public final synthetic c:Lxyj;

.field public final synthetic d:Lycb;

.field public final synthetic e:Ltyr;

.field public final synthetic f:Ltys;

.field public final synthetic g:I


# direct methods
.method public synthetic constructor <init>(Ltyt;JLxyj;Lycb;Ltyr;Ltys;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltyg;->a:Ltyt;

    .line 5
    .line 6
    iput-wide p2, p0, Ltyg;->b:J

    .line 7
    .line 8
    iput-object p4, p0, Ltyg;->c:Lxyj;

    .line 9
    .line 10
    iput-object p5, p0, Ltyg;->d:Lycb;

    .line 11
    .line 12
    iput-object p6, p0, Ltyg;->e:Ltyr;

    .line 13
    .line 14
    iput-object p7, p0, Ltyg;->f:Ltys;

    .line 15
    .line 16
    iput p8, p0, Ltyg;->g:I

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 9

    .line 1
    iget-object v0, p0, Ltyg;->a:Ltyt;

    .line 2
    .line 3
    iget-object v1, v0, Ltyt;->i:Lucg;

    .line 4
    .line 5
    invoke-virtual {v1}, Lucg;->e()J

    .line 6
    .line 7
    .line 8
    move-result-wide v1

    .line 9
    iget-wide v3, p0, Ltyg;->b:J

    .line 10
    .line 11
    sub-long v7, v1, v3

    .line 12
    .line 13
    new-instance v1, Ltym;

    .line 14
    .line 15
    iget-object v2, p0, Ltyg;->c:Lxyj;

    .line 16
    .line 17
    iget-object v3, p0, Ltyg;->d:Lycb;

    .line 18
    .line 19
    iget-object v4, p0, Ltyg;->e:Ltyr;

    .line 20
    .line 21
    iget-object v5, p0, Ltyg;->f:Ltys;

    .line 22
    .line 23
    iget v6, p0, Ltyg;->g:I

    .line 24
    .line 25
    invoke-direct/range {v1 .. v8}, Ltym;-><init>(Lxyj;Lycb;Ltyr;Ltys;IJ)V

    .line 26
    .line 27
    .line 28
    invoke-static {v1}, Lwnx;->c(Ljava/lang/Runnable;)Ljava/lang/Runnable;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    new-instance v1, Lycw;

    .line 33
    .line 34
    const/4 v2, 0x0

    .line 35
    invoke-static {p0, v2}, Ljava/util/concurrent/Executors;->callable(Ljava/lang/Runnable;Ljava/lang/Object;)Ljava/util/concurrent/Callable;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    invoke-direct {v1, p0}, Lycw;-><init>(Ljava/util/concurrent/Callable;)V

    .line 40
    .line 41
    .line 42
    iget-object p0, v0, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 43
    .line 44
    invoke-interface {p0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 45
    .line 46
    .line 47
    return-void
.end method
