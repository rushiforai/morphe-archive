.class public final synthetic Lkeu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lkev;

.field public final synthetic b:Ljava/util/List;

.field public final synthetic c:Z

.field public final synthetic d:Lycb;

.field public final synthetic e:Ljava/util/List;


# direct methods
.method public synthetic constructor <init>(Lkev;Ljava/util/List;ZLycb;Ljava/util/List;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkeu;->a:Lkev;

    .line 5
    .line 6
    iput-object p2, p0, Lkeu;->b:Ljava/util/List;

    .line 7
    .line 8
    iput-boolean p3, p0, Lkeu;->c:Z

    .line 9
    .line 10
    iput-object p4, p0, Lkeu;->d:Lycb;

    .line 11
    .line 12
    iput-object p5, p0, Lkeu;->e:Ljava/util/List;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 7

    .line 1
    sget-object v0, Lkex;->a:Lxhg;

    .line 2
    .line 3
    iget-object v0, p0, Lkeu;->a:Lkev;

    .line 4
    .line 5
    invoke-interface {v0}, Lkev;->a()V

    .line 6
    .line 7
    .line 8
    new-instance v2, Lnoi;

    .line 9
    .line 10
    invoke-direct {v2}, Lnoi;-><init>()V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lkeu;->d:Lycb;

    .line 14
    .line 15
    const/4 v1, 0x1

    .line 16
    new-array v1, v1, [Lycb;

    .line 17
    .line 18
    const/4 v3, 0x0

    .line 19
    aput-object v0, v1, v3

    .line 20
    .line 21
    invoke-static {v1}, Lxku;->aK([Lycb;)Laccp;

    .line 22
    .line 23
    .line 24
    move-result-object v6

    .line 25
    iget-boolean v3, p0, Lkeu;->c:Z

    .line 26
    .line 27
    new-instance v0, Lkdo;

    .line 28
    .line 29
    iget-object v1, p0, Lkeu;->b:Ljava/util/List;

    .line 30
    .line 31
    iget-object v4, p0, Lkeu;->e:Ljava/util/List;

    .line 32
    .line 33
    const/4 v5, 0x0

    .line 34
    invoke-direct/range {v0 .. v5}, Lkdo;-><init>(Ljava/util/List;Lnoi;ZLjava/util/List;I)V

    .line 35
    .line 36
    .line 37
    sget-object p0, Lnqi;->a:Lnqi;

    .line 38
    .line 39
    invoke-static {v0}, Ljava/util/concurrent/Executors;->callable(Ljava/lang/Runnable;)Ljava/util/concurrent/Callable;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    invoke-virtual {v6, v0, p0}, Laccp;->b(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 44
    .line 45
    .line 46
    return-void
.end method
