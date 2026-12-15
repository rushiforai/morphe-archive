.class public final Lsxk;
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
    iput-object p1, p0, Lsxk;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Lsxk;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Lsxk;->c:Labug;

    .line 9
    .line 10
    iput-object p4, p0, Lsxk;->d:Labug;

    .line 11
    .line 12
    iput-object p5, p0, Lsxk;->e:Labug;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a()Lsxj;
    .locals 7

    .line 1
    iget-object v0, p0, Lsxk;->a:Labug;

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
    check-cast v1, Lsyv;

    .line 9
    .line 10
    iget-object v0, p0, Lsxk;->c:Labug;

    .line 11
    .line 12
    iget-object v2, p0, Lsxk;->b:Labug;

    .line 13
    .line 14
    invoke-static {v2}, Labua;->a(Labug;)Labso;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    move-object v3, v0

    .line 23
    check-cast v3, Lsxq;

    .line 24
    .line 25
    iget-object v0, p0, Lsxk;->d:Labug;

    .line 26
    .line 27
    check-cast v0, Labuc;

    .line 28
    .line 29
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 30
    .line 31
    move-object v4, v0

    .line 32
    check-cast v4, Llhc;

    .line 33
    .line 34
    iget-object p0, p0, Lsxk;->e:Labug;

    .line 35
    .line 36
    invoke-static {p0}, Labua;->a(Labug;)Labso;

    .line 37
    .line 38
    .line 39
    move-result-object v5

    .line 40
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    iget-object v6, p0, Lnqa;->b:Lycf;

    .line 45
    .line 46
    new-instance v0, Lsxj;

    .line 47
    .line 48
    invoke-direct/range {v0 .. v6}, Lsxj;-><init>(Lsyv;Labso;Lsxq;Llhc;Labso;Ljava/util/concurrent/Executor;)V

    .line 49
    .line 50
    .line 51
    return-object v0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lsxk;->a()Lsxj;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
