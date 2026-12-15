.class public final Ltkq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final a:Labug;

.field private final b:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltkq;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Ltkq;->b:Labug;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Ltkp;
    .locals 3

    .line 1
    iget-object v0, p0, Ltkq;->a:Labug;

    .line 2
    .line 3
    check-cast v0, Lsps;

    .line 4
    .line 5
    invoke-virtual {v0}, Lsps;->a()Lspq;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object p0, p0, Ltkq;->b:Labug;

    .line 10
    .line 11
    check-cast p0, Lspk;

    .line 12
    .line 13
    invoke-virtual {p0}, Lspk;->a()Lylb;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-static {}, Lnqj;->a()Lycf;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    new-instance v2, Ltkp;

    .line 22
    .line 23
    invoke-direct {v2, v0, p0, v1}, Ltkp;-><init>(Lspq;Lylb;Ljava/util/concurrent/Executor;)V

    .line 24
    .line 25
    .line 26
    return-object v2
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Ltkq;->a()Ltkp;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
