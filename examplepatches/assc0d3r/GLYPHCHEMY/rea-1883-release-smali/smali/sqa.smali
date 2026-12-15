.class public final Lsqa;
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
    iput-object p1, p0, Lsqa;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Lsqa;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Lsqa;->c:Labug;

    .line 9
    .line 10
    iput-object p4, p0, Lsqa;->d:Labug;

    .line 11
    .line 12
    iput-object p5, p0, Lsqa;->e:Labug;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a()Lspy;
    .locals 7

    .line 1
    iget-object v0, p0, Lsqa;->a:Labug;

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
    check-cast v1, Lsl;

    .line 9
    .line 10
    iget-object v0, p0, Lsqa;->b:Labug;

    .line 11
    .line 12
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    move-object v2, v0

    .line 17
    check-cast v2, Ltea;

    .line 18
    .line 19
    iget-object v0, p0, Lsqa;->c:Labug;

    .line 20
    .line 21
    check-cast v0, Lsqu;

    .line 22
    .line 23
    invoke-virtual {v0}, Lsqu;->a()Lsqt;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    iget-object v0, p0, Lsqa;->d:Labug;

    .line 28
    .line 29
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    move-object v4, v0

    .line 34
    check-cast v4, Ladci;

    .line 35
    .line 36
    iget-object p0, p0, Lsqa;->e:Labug;

    .line 37
    .line 38
    invoke-static {}, Lnqj;->c()Lycf;

    .line 39
    .line 40
    .line 41
    move-result-object v5

    .line 42
    check-cast p0, Luch;

    .line 43
    .line 44
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 45
    .line 46
    .line 47
    move-result-object v6

    .line 48
    new-instance v0, Lspy;

    .line 49
    .line 50
    invoke-direct/range {v0 .. v6}, Lspy;-><init>(Lsl;Ltea;Lsqt;Ladci;Ljava/util/concurrent/Executor;Landroid/content/Context;)V

    .line 51
    .line 52
    .line 53
    return-object v0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lsqa;->a()Lspy;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
