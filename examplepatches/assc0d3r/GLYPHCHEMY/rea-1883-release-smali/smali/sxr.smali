.class public final Lsxr;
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

.field private final g:Labug;

.field private final h:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lsxr;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Lsxr;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Lsxr;->c:Labug;

    .line 9
    .line 10
    iput-object p4, p0, Lsxr;->d:Labug;

    .line 11
    .line 12
    iput-object p5, p0, Lsxr;->e:Labug;

    .line 13
    .line 14
    iput-object p6, p0, Lsxr;->f:Labug;

    .line 15
    .line 16
    iput-object p7, p0, Lsxr;->g:Labug;

    .line 17
    .line 18
    iput-object p8, p0, Lsxr;->h:Labug;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 9

    .line 1
    iget-object v0, p0, Lsxr;->a:Labug;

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
    check-cast v1, Llhc;

    .line 9
    .line 10
    iget-object v0, p0, Lsxr;->b:Labug;

    .line 11
    .line 12
    invoke-static {v0}, Labua;->a(Labug;)Labso;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    iget-object v0, p0, Lsxr;->c:Labug;

    .line 17
    .line 18
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    move-object v3, v0

    .line 23
    check-cast v3, Lsxy;

    .line 24
    .line 25
    iget-object v0, p0, Lsxr;->d:Labug;

    .line 26
    .line 27
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    move-object v4, v0

    .line 32
    check-cast v4, Lszd;

    .line 33
    .line 34
    iget-object v0, p0, Lsxr;->e:Labug;

    .line 35
    .line 36
    check-cast v0, Lsxu;

    .line 37
    .line 38
    invoke-virtual {v0}, Lsxu;->a()Lsxt;

    .line 39
    .line 40
    .line 41
    move-result-object v5

    .line 42
    iget-object v0, p0, Lsxr;->f:Labug;

    .line 43
    .line 44
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    move-object v6, v0

    .line 49
    check-cast v6, Ltkh;

    .line 50
    .line 51
    iget-object v0, p0, Lsxr;->g:Labug;

    .line 52
    .line 53
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    move-object v7, v0

    .line 58
    check-cast v7, Ladci;

    .line 59
    .line 60
    iget-object p0, p0, Lsxr;->h:Labug;

    .line 61
    .line 62
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    move-object v8, p0

    .line 67
    check-cast v8, Lsxq;

    .line 68
    .line 69
    new-instance v0, Lsxo;

    .line 70
    .line 71
    invoke-direct/range {v0 .. v8}, Lsxo;-><init>(Llhc;Labso;Lsxy;Lszd;Lsxt;Ltkh;Ladci;Lsxq;)V

    .line 72
    .line 73
    .line 74
    return-object v0
.end method
