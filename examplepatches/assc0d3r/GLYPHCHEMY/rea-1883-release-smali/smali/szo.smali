.class public final Lszo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final a:Labug;

.field private final b:Labug;

.field private final c:Labug;

.field private final d:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lszo;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Lszo;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Lszo;->c:Labug;

    .line 9
    .line 10
    iput-object p4, p0, Lszo;->d:Labug;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a()Lszn;
    .locals 6

    .line 1
    iget-object v0, p0, Lszo;->a:Labug;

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
    check-cast v1, Luci;

    .line 9
    .line 10
    iget-object v0, p0, Lszo;->b:Labug;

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
    check-cast v2, Llhc;

    .line 18
    .line 19
    iget-object v0, p0, Lszo;->c:Labug;

    .line 20
    .line 21
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    move-object v3, v0

    .line 26
    check-cast v3, Luci;

    .line 27
    .line 28
    iget-object p0, p0, Lszo;->d:Labug;

    .line 29
    .line 30
    check-cast p0, Labuc;

    .line 31
    .line 32
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 33
    .line 34
    move-object v4, p0

    .line 35
    check-cast v4, Llhc;

    .line 36
    .line 37
    new-instance v5, Ltbn;

    .line 38
    .line 39
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 40
    .line 41
    .line 42
    new-instance v0, Lszn;

    .line 43
    .line 44
    invoke-direct/range {v0 .. v5}, Lszn;-><init>(Luci;Llhc;Luci;Llhc;Ltbm;)V

    .line 45
    .line 46
    .line 47
    return-object v0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lszo;->a()Lszn;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
