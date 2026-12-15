.class public final Lsxi;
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
    iput-object p1, p0, Lsxi;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Lsxi;->b:Labug;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Lylb;
    .locals 2

    .line 1
    iget-object v0, p0, Lsxi;->a:Labug;

    .line 2
    .line 3
    check-cast v0, Labuc;

    .line 4
    .line 5
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v0, Ljava/util/Set;

    .line 8
    .line 9
    iget-object p0, p0, Lsxi;->b:Labug;

    .line 10
    .line 11
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Ladci;

    .line 16
    .line 17
    new-instance v1, Lylb;

    .line 18
    .line 19
    invoke-direct {v1, v0, p0}, Lylb;-><init>(Ljava/util/Set;Ladci;)V

    .line 20
    .line 21
    .line 22
    return-object v1
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lsxi;->a()Lylb;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
