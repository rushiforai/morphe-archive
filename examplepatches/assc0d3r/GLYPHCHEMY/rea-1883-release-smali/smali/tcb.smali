.class public final Ltcb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final a:Labug;

.field private final b:Labug;

.field private final c:Labug;

.field private final d:Labug;

.field private final e:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltcb;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Ltcb;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Ltcb;->c:Labug;

    .line 9
    .line 10
    iput-object p4, p0, Ltcb;->d:Labug;

    .line 11
    .line 12
    iput-object p5, p0, Ltcb;->e:Labug;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a()Ltca;
    .locals 8

    .line 1
    iget-object v0, p0, Ltcb;->a:Labug;

    .line 2
    .line 3
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    move-object v1, v0

    .line 8
    check-cast v1, Ltea;

    .line 9
    .line 10
    iget-object v0, p0, Ltcb;->e:Labug;

    .line 11
    .line 12
    iget-object v2, p0, Ltcb;->d:Labug;

    .line 13
    .line 14
    iget-object v3, p0, Ltcb;->c:Labug;

    .line 15
    .line 16
    iget-object p0, p0, Ltcb;->b:Labug;

    .line 17
    .line 18
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    invoke-static {}, Lnqj;->c()Lycf;

    .line 31
    .line 32
    .line 33
    move-result-object v5

    .line 34
    invoke-static {}, Lnqj;->c()Lycf;

    .line 35
    .line 36
    .line 37
    move-result-object v6

    .line 38
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    move-object v7, v0

    .line 43
    check-cast v7, Lmbk;

    .line 44
    .line 45
    new-instance v0, Ltca;

    .line 46
    .line 47
    check-cast p0, Lylb;

    .line 48
    .line 49
    check-cast v3, Lylb;

    .line 50
    .line 51
    move-object v4, v2

    .line 52
    check-cast v4, Lylb;

    .line 53
    .line 54
    move-object v2, p0

    .line 55
    invoke-direct/range {v0 .. v7}, Ltca;-><init>(Ltea;Lylb;Lylb;Lylb;Ljava/util/concurrent/Executor;Lycf;Lmbk;)V

    .line 56
    .line 57
    .line 58
    return-object v0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Ltcb;->a()Ltca;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
