.class public final Luxb;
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


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luxb;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Luxb;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Luxb;->c:Labug;

    .line 9
    .line 10
    iput-object p4, p0, Luxb;->d:Labug;

    .line 11
    .line 12
    iput-object p5, p0, Luxb;->e:Labug;

    .line 13
    .line 14
    iput-object p6, p0, Luxb;->f:Labug;

    .line 15
    .line 16
    iput-object p7, p0, Luxb;->g:Labug;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a()Luww;
    .locals 8

    .line 1
    iget-object v0, p0, Luxb;->a:Labug;

    .line 2
    .line 3
    check-cast v0, Luxm;

    .line 4
    .line 5
    invoke-virtual {v0}, Luxm;->a()Luxl;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    iget-object v0, p0, Luxb;->b:Labug;

    .line 10
    .line 11
    check-cast v0, Luxa;

    .line 12
    .line 13
    invoke-virtual {v0}, Luxa;->a()Luwy;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    iget-object v0, p0, Luxb;->c:Labug;

    .line 18
    .line 19
    check-cast v0, Luwz;

    .line 20
    .line 21
    invoke-virtual {v0}, Luwz;->a()Luwy;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    iget-object v0, p0, Luxb;->d:Labug;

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
    check-cast v4, Ljava/util/concurrent/Executor;

    .line 33
    .line 34
    iget-object v0, p0, Luxb;->e:Labug;

    .line 35
    .line 36
    invoke-static {v0}, Labua;->a(Labug;)Labso;

    .line 37
    .line 38
    .line 39
    move-result-object v5

    .line 40
    iget-object v0, p0, Luxb;->f:Labug;

    .line 41
    .line 42
    check-cast v0, Luwh;

    .line 43
    .line 44
    invoke-virtual {v0}, Luwh;->a()Lvet;

    .line 45
    .line 46
    .line 47
    move-result-object v6

    .line 48
    iget-object v7, p0, Luxb;->g:Labug;

    .line 49
    .line 50
    new-instance v0, Luww;

    .line 51
    .line 52
    invoke-direct/range {v0 .. v7}, Luww;-><init>(Luxl;Lwsj;Lwsj;Ljava/util/concurrent/Executor;Labso;Lvet;Lactd;)V

    .line 53
    .line 54
    .line 55
    return-object v0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Luxb;->a()Luww;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
