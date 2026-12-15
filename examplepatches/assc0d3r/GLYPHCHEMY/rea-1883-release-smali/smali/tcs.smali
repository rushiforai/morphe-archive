.class public final Ltcs;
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

.field private final f:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltcs;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Ltcs;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Ltcs;->c:Labug;

    .line 9
    .line 10
    iput-object p4, p0, Ltcs;->d:Labug;

    .line 11
    .line 12
    iput-object p5, p0, Ltcs;->e:Labug;

    .line 13
    .line 14
    iput-object p6, p0, Ltcs;->f:Labug;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final a()Ltcr;
    .locals 7

    .line 1
    iget-object v0, p0, Ltcs;->a:Labug;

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
    iget-object v0, p0, Ltcs;->b:Labug;

    .line 11
    .line 12
    check-cast v0, Ltcm;

    .line 13
    .line 14
    invoke-virtual {v0}, Ltcm;->a()Laalr;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    iget-object v0, p0, Ltcs;->c:Labug;

    .line 19
    .line 20
    check-cast v0, Ltcx;

    .line 21
    .line 22
    invoke-virtual {v0}, Ltcx;->a()Lylb;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    iget-object v0, p0, Ltcs;->d:Labug;

    .line 27
    .line 28
    check-cast v0, Ltkb;

    .line 29
    .line 30
    invoke-virtual {v0}, Ltkb;->a()Ltka;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    iget-object v0, p0, Ltcs;->e:Labug;

    .line 35
    .line 36
    check-cast v0, Ltaw;

    .line 37
    .line 38
    invoke-virtual {v0}, Ltaw;->a()Limy;

    .line 39
    .line 40
    .line 41
    move-result-object v5

    .line 42
    iget-object p0, p0, Ltcs;->f:Labug;

    .line 43
    .line 44
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    move-object v6, p0

    .line 49
    check-cast v6, Ladci;

    .line 50
    .line 51
    new-instance v0, Ltcr;

    .line 52
    .line 53
    invoke-direct/range {v0 .. v6}, Ltcr;-><init>(Luci;Laalr;Lylb;Ltka;Limy;Ladci;)V

    .line 54
    .line 55
    .line 56
    return-object v0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Ltcs;->a()Ltcr;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
