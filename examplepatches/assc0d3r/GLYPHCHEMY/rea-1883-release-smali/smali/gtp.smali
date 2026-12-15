.class public final Lgtp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final a:Labug;

.field private final b:Labug;

.field private final c:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgtp;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Lgtp;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Lgtp;->c:Labug;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a()Lgto;
    .locals 8

    .line 1
    iget-object v0, p0, Lgtp;->a:Labug;

    .line 2
    .line 3
    invoke-static {}, Lnqj;->b()Lycf;

    .line 4
    .line 5
    .line 6
    move-result-object v2

    .line 7
    invoke-static {}, Lnqo;->a()Lycf;

    .line 8
    .line 9
    .line 10
    move-result-object v3

    .line 11
    check-cast v0, Lgte;

    .line 12
    .line 13
    invoke-virtual {v0}, Lgte;->a()Lgtd;

    .line 14
    .line 15
    .line 16
    move-result-object v4

    .line 17
    iget-object v0, p0, Lgtp;->b:Labug;

    .line 18
    .line 19
    check-cast v0, Lgtx;

    .line 20
    .line 21
    invoke-virtual {v0}, Lgtx;->a()Lgtw;

    .line 22
    .line 23
    .line 24
    move-result-object v5

    .line 25
    iget-object p0, p0, Lgtp;->c:Labug;

    .line 26
    .line 27
    check-cast p0, Lgth;

    .line 28
    .line 29
    invoke-virtual {p0}, Lgth;->a()Lmmr;

    .line 30
    .line 31
    .line 32
    move-result-object v6

    .line 33
    invoke-static {}, Lppx;->a()Lqhw;

    .line 34
    .line 35
    .line 36
    move-result-object v7

    .line 37
    new-instance v1, Lgto;

    .line 38
    .line 39
    invoke-direct/range {v1 .. v7}, Lgto;-><init>(Lyce;Ljava/util/concurrent/Executor;Lgtd;Lgtw;Lmmr;Lqhw;)V

    .line 40
    .line 41
    .line 42
    return-object v1
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lgtp;->a()Lgto;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
