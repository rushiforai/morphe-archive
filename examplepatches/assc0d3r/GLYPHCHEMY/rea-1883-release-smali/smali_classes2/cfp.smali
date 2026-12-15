.class public Lcfp;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public c:Z

.field public d:Lcsv;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static final d(Lcfn;)V
    .locals 1

    .line 1
    const-string v0, "history"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method protected a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final b()V
    .locals 6

    .line 1
    iget-object v0, p0, Lcfp;->d:Lcsv;

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    iget-boolean v1, p0, Lcfp;->c:Z

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    invoke-virtual {v0, p0, v2}, Lcsv;->t(Lcfp;Lcfk;)V

    .line 11
    .line 12
    .line 13
    :cond_0
    iget-object v1, v0, Lcsv;->c:Ljava/lang/Object;

    .line 14
    .line 15
    iget-object v0, v0, Lcsv;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast v1, Lcfq;

    .line 18
    .line 19
    iget-object v3, v1, Lcfq;->e:Lcfp;

    .line 20
    .line 21
    invoke-static {p0, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    const/4 v4, 0x0

    .line 26
    if-eqz v3, :cond_4

    .line 27
    .line 28
    iget v3, v1, Lcfq;->d:I

    .line 29
    .line 30
    const/4 v5, -0x1

    .line 31
    if-ne v3, v5, :cond_4

    .line 32
    .line 33
    iget-object v3, v1, Lcfq;->c:Lcfm;

    .line 34
    .line 35
    if-nez v3, :cond_1

    .line 36
    .line 37
    invoke-virtual {v1, v5}, Lcfq;->a(I)Lcfm;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    :cond_1
    iput-object v2, v1, Lcfq;->c:Lcfm;

    .line 42
    .line 43
    iput v4, v1, Lcfq;->d:I

    .line 44
    .line 45
    iput-object v2, v1, Lcfq;->e:Lcfp;

    .line 46
    .line 47
    if-nez v3, :cond_2

    .line 48
    .line 49
    check-cast v0, Lacjv;

    .line 50
    .line 51
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast v0, Lapc;

    .line 54
    .line 55
    iget-object v0, v0, Lapc;->a:Ljava/lang/Object;

    .line 56
    .line 57
    if-eqz v0, :cond_3

    .line 58
    .line 59
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_2
    invoke-virtual {v3}, Lcfm;->b()V

    .line 64
    .line 65
    .line 66
    :cond_3
    :goto_0
    iget-object v0, v1, Lcfq;->f:Ladjd;

    .line 67
    .line 68
    sget-object v1, Lcfr;->a:Lcfr;

    .line 69
    .line 70
    invoke-virtual {v0, v1}, Ladjd;->e(Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    :cond_4
    iput-boolean v4, p0, Lcfp;->c:Z

    .line 74
    .line 75
    :cond_5
    return-void
.end method

.method protected c(Z)V
    .locals 0

    .line 1
    return-void
.end method
