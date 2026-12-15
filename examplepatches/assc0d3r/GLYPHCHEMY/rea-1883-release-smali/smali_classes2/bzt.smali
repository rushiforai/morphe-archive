.class public final Lbzt;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:I

.field public final b:I

.field final synthetic c:Lbzv;

.field final synthetic d:Lbzn;

.field final synthetic e:Lbzq;

.field final synthetic f:I

.field final synthetic g:Lfjk;

.field final synthetic h:Lcdy;

.field public final i:Lcsb;


# direct methods
.method public constructor <init>(Lfjk;Lbzv;Lbzn;Lbzq;Lcdy;I)V
    .locals 0

    .line 1
    iput-object p1, p0, Lbzt;->g:Lfjk;

    .line 2
    .line 3
    iput-object p2, p0, Lbzt;->c:Lbzv;

    .line 4
    .line 5
    iput-object p3, p0, Lbzt;->d:Lbzn;

    .line 6
    .line 7
    iput-object p4, p0, Lbzt;->e:Lbzq;

    .line 8
    .line 9
    iput-object p5, p0, Lbzt;->h:Lcdy;

    .line 10
    .line 11
    iput p6, p0, Lbzt;->f:I

    .line 12
    .line 13
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    iget p2, p1, Lfjk;->d:I

    .line 17
    .line 18
    iput p2, p0, Lbzt;->a:I

    .line 19
    .line 20
    iget p2, p1, Lfjk;->c:I

    .line 21
    .line 22
    iput p2, p0, Lbzt;->b:I

    .line 23
    .line 24
    new-instance p2, Lcsb;

    .line 25
    .line 26
    const/4 p3, 0x0

    .line 27
    invoke-direct {p2, p3}, Lcsb;-><init>([B)V

    .line 28
    .line 29
    .line 30
    iget p3, p1, Lfjk;->a:I

    .line 31
    .line 32
    iput p3, p2, Lcsb;->a:I

    .line 33
    .line 34
    iget p1, p1, Lfjk;->b:I

    .line 35
    .line 36
    iput p1, p2, Lcsb;->b:I

    .line 37
    .line 38
    iput-object p2, p0, Lbzt;->i:Lcsb;

    .line 39
    .line 40
    return-void
.end method


# virtual methods
.method public final a(Lbzm;Lcbw;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lbzt;->h:Lcdy;

    .line 2
    .line 3
    invoke-virtual {v0}, Lcdy;->d()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget-boolean v1, p1, Lbzm;->b:Z

    .line 10
    .line 11
    if-nez v1, :cond_1

    .line 12
    .line 13
    new-instance v1, Lcbg;

    .line 14
    .line 15
    invoke-direct {v1}, Lcbg;-><init>()V

    .line 16
    .line 17
    .line 18
    const/4 v2, 0x1

    .line 19
    invoke-virtual {v1, v0, v2}, Lcbg;->d(Lcdy;Z)V

    .line 20
    .line 21
    .line 22
    iget-object v2, p1, Lbzm;->a:Landroid/hardware/HardwareBuffer;

    .line 23
    .line 24
    iget-object v3, p0, Lbzt;->c:Lbzv;

    .line 25
    .line 26
    iget-object v4, p0, Lbzt;->d:Lbzn;

    .line 27
    .line 28
    iget-object v5, p0, Lbzt;->e:Lbzq;

    .line 29
    .line 30
    new-instance v6, Lbzs;

    .line 31
    .line 32
    invoke-direct {v6, v3, v4, p1, v5}, Lbzs;-><init>(Lbzv;Lbzn;Lbzm;Lbzq;)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v1, v0, v2, p2, v6}, Lcbg;->c(Lcdy;Landroid/hardware/HardwareBuffer;Lcbw;Lacxs;)V

    .line 36
    .line 37
    .line 38
    iget p0, p0, Lbzt;->f:I

    .line 39
    .line 40
    const/4 v2, -0x1

    .line 41
    if-eq p0, v2, :cond_0

    .line 42
    .line 43
    iget-object v2, v1, Lcbg;->a:Ljava/util/HashMap;

    .line 44
    .line 45
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 46
    .line 47
    .line 48
    move-result-object v3

    .line 49
    invoke-interface {v2, v0, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    iget-object v2, v1, Lcbg;->b:Lcbi;

    .line 53
    .line 54
    iget-object v3, v0, Lcdy;->a:Ljava/lang/Object;

    .line 55
    .line 56
    invoke-interface {v2, v3, p0}, Lcbi;->c(Lcbj;I)V

    .line 57
    .line 58
    .line 59
    :cond_0
    invoke-interface {v5, v0, v1, p1, p2}, Lbzq;->b(Lcdy;Lcbg;Lbzm;Lcbw;)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v1}, Lcbg;->a()V

    .line 63
    .line 64
    .line 65
    :cond_1
    return-void
.end method
