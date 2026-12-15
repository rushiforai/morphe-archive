.class public final Litk;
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
    iput-object p1, p0, Litk;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Litk;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Litk;->c:Labug;

    .line 9
    .line 10
    iput-object p4, p0, Litk;->d:Labug;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a()Litj;
    .locals 6

    .line 1
    iget-object v0, p0, Litk;->a:Labug;

    .line 2
    .line 3
    check-cast v0, Luch;

    .line 4
    .line 5
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    iget-object v0, p0, Litk;->d:Labug;

    .line 10
    .line 11
    iget-object v2, p0, Litk;->c:Labug;

    .line 12
    .line 13
    iget-object p0, p0, Litk;->b:Labug;

    .line 14
    .line 15
    invoke-static {p0}, Labua;->a(Labug;)Labso;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-static {v2}, Labua;->a(Labug;)Labso;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    invoke-static {}, Lnqj;->c()Lycf;

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    invoke-static {v0}, Labua;->a(Labug;)Labso;

    .line 28
    .line 29
    .line 30
    move-result-object v5

    .line 31
    new-instance v0, Litj;

    .line 32
    .line 33
    move-object v2, p0

    .line 34
    invoke-direct/range {v0 .. v5}, Litj;-><init>(Landroid/content/Context;Labso;Labso;Ljava/util/concurrent/Executor;Labso;)V

    .line 35
    .line 36
    .line 37
    return-object v0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Litk;->a()Litj;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
