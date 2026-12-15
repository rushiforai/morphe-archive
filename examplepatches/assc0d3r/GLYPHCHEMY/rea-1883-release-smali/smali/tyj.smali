.class public final synthetic Ltyj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field public final synthetic a:Ltyt;

.field public final synthetic b:Ltzv;

.field public final synthetic c:Ltxx;

.field public final synthetic d:Z

.field public final synthetic e:Ltxf;

.field public final synthetic f:Ljava/lang/String;


# direct methods
.method public synthetic constructor <init>(Ltyt;Ltzv;Ltxx;ZLtxf;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltyj;->a:Ltyt;

    .line 5
    .line 6
    iput-object p2, p0, Ltyj;->b:Ltzv;

    .line 7
    .line 8
    iput-object p3, p0, Ltyj;->c:Ltxx;

    .line 9
    .line 10
    iput-boolean p4, p0, Ltyj;->d:Z

    .line 11
    .line 12
    iput-object p5, p0, Ltyj;->e:Ltxf;

    .line 13
    .line 14
    iput-object p6, p0, Ltyj;->f:Ljava/lang/String;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 9

    .line 1
    iget-object v1, p0, Ltyj;->a:Ltyt;

    .line 2
    .line 3
    iget-object v0, v1, Ltyt;->k:Lysr;

    .line 4
    .line 5
    iget-object v2, p0, Ltyj;->b:Ltzv;

    .line 6
    .line 7
    iget-object v3, v1, Ltyt;->l:Lysr;

    .line 8
    .line 9
    iget-object v2, v2, Ltzv;->a:Ljava/lang/String;

    .line 10
    .line 11
    invoke-virtual {v0, v2}, Lysr;->u(Ljava/lang/String;)Lycb;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v3, v2}, Lysr;->u(Ljava/lang/String;)Lycb;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    const/4 v2, 0x2

    .line 20
    new-array v2, v2, [Lycb;

    .line 21
    .line 22
    const/4 v4, 0x0

    .line 23
    aput-object v0, v2, v4

    .line 24
    .line 25
    const/4 v4, 0x1

    .line 26
    aput-object v3, v2, v4

    .line 27
    .line 28
    new-instance v8, Lucg;

    .line 29
    .line 30
    new-instance v5, Laccp;

    .line 31
    .line 32
    invoke-static {v2}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    invoke-direct {v5, v4, v2}, Laccp;-><init>(ZLwyx;)V

    .line 37
    .line 38
    .line 39
    invoke-direct {v8, v5}, Lucg;-><init>(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    iget-object v4, p0, Ltyj;->c:Ltxx;

    .line 43
    .line 44
    iget-boolean v5, p0, Ltyj;->d:Z

    .line 45
    .line 46
    iget-object v6, p0, Ltyj;->e:Ltxf;

    .line 47
    .line 48
    iget-object v7, p0, Ltyj;->f:Ljava/lang/String;

    .line 49
    .line 50
    move-object v2, v0

    .line 51
    new-instance v0, Ltyk;

    .line 52
    .line 53
    invoke-direct/range {v0 .. v7}, Ltyk;-><init>(Ltyt;Lycb;Lycb;Ltxx;ZLtxf;Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    iget-object p0, v1, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 57
    .line 58
    invoke-virtual {v8, v0, p0}, Lucg;->y(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    return-object p0
.end method
