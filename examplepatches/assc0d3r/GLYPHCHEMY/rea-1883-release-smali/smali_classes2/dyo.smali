.class final Ldyo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldwj;


# instance fields
.field final synthetic a:Ldyp;

.field final synthetic b:Limy;


# direct methods
.method public constructor <init>(Ldyp;Limy;)V
    .locals 0

    .line 1
    iput-object p2, p0, Ldyo;->b:Limy;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ldyo;->a:Ldyp;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final b(Ljava/lang/Object;)V
    .locals 7

    .line 1
    iget-object v0, p0, Ldyo;->a:Ldyp;

    .line 2
    .line 3
    iget-object p0, p0, Ldyo;->b:Limy;

    .line 4
    .line 5
    invoke-virtual {v0, p0}, Ldyp;->e(Limy;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_1

    .line 10
    .line 11
    iget-object v1, v0, Ldyp;->a:Ldxm;

    .line 12
    .line 13
    iget-object v1, v1, Ldxm;->l:Ldxv;

    .line 14
    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    iget-object v2, p0, Limy;->b:Ljava/lang/Object;

    .line 18
    .line 19
    invoke-interface {v2}, Ldwk;->g()I

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    invoke-virtual {v1, v2}, Ldxv;->c(I)Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-eqz v1, :cond_0

    .line 28
    .line 29
    iput-object p1, v0, Ldyp;->c:Ljava/lang/Object;

    .line 30
    .line 31
    iget-object p0, v0, Ldyp;->b:Ldxk;

    .line 32
    .line 33
    check-cast p0, Ldxo;

    .line 34
    .line 35
    const/4 p1, 0x2

    .line 36
    invoke-virtual {p0, p1}, Ldxo;->g(I)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    iget-object v1, v0, Ldyp;->b:Ldxk;

    .line 41
    .line 42
    iget-object v2, p0, Limy;->c:Ljava/lang/Object;

    .line 43
    .line 44
    iget-object v4, p0, Limy;->b:Ljava/lang/Object;

    .line 45
    .line 46
    invoke-interface {v4}, Ldwk;->g()I

    .line 47
    .line 48
    .line 49
    move-result v5

    .line 50
    iget-object v6, v0, Ldyp;->d:Ldxj;

    .line 51
    .line 52
    move-object v3, p1

    .line 53
    invoke-interface/range {v1 .. v6}, Ldxk;->d(Ldvx;Ljava/lang/Object;Ldwk;ILdvx;)V

    .line 54
    .line 55
    .line 56
    :cond_1
    :goto_0
    return-void
.end method

.method public final e(Ljava/lang/Exception;)V
    .locals 3

    .line 1
    iget-object v0, p0, Ldyo;->a:Ldyp;

    .line 2
    .line 3
    iget-object p0, p0, Ldyo;->b:Limy;

    .line 4
    .line 5
    invoke-virtual {v0, p0}, Ldyp;->e(Limy;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iget-object v1, v0, Ldyp;->d:Ldxj;

    .line 12
    .line 13
    iget-object p0, p0, Limy;->b:Ljava/lang/Object;

    .line 14
    .line 15
    invoke-interface {p0}, Ldwk;->g()I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    iget-object v0, v0, Ldyp;->b:Ldxk;

    .line 20
    .line 21
    invoke-interface {v0, v1, p1, p0, v2}, Ldxk;->b(Ldvx;Ljava/lang/Exception;Ldwk;I)V

    .line 22
    .line 23
    .line 24
    :cond_0
    return-void
.end method
