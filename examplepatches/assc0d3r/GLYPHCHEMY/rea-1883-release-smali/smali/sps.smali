.class public final Lsps;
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
    iput-object p1, p0, Lsps;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Lsps;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Lsps;->c:Labug;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a()Lspq;
    .locals 4

    .line 1
    iget-object v0, p0, Lsps;->a:Labug;

    .line 2
    .line 3
    check-cast v0, Luch;

    .line 4
    .line 5
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    new-instance v1, Lspr;

    .line 10
    .line 11
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iget-object v2, p0, Lsps;->b:Labug;

    .line 15
    .line 16
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    check-cast v2, Lspl;

    .line 21
    .line 22
    iget-object p0, p0, Lsps;->c:Labug;

    .line 23
    .line 24
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Ladci;

    .line 29
    .line 30
    new-instance v3, Lspq;

    .line 31
    .line 32
    invoke-direct {v3, v0, v1, v2, p0}, Lspq;-><init>(Landroid/content/Context;Lspr;Lspl;Ladci;)V

    .line 33
    .line 34
    .line 35
    return-object v3
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lsps;->a()Lspq;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
