.class final Ldxx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lehn;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ldxw;I)V
    .locals 0

    .line 1
    iput p2, p0, Ldxx;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ldxx;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Ldxy;I)V
    .locals 0

    .line 12
    iput p2, p0, Ldxx;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Ldxx;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final synthetic a()Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Ldxx;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Ldxx;->a:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    new-instance v0, Ldxo;

    .line 8
    .line 9
    check-cast p0, Ldxw;

    .line 10
    .line 11
    iget-object v1, p0, Ldxw;->c:Lliv;

    .line 12
    .line 13
    iget-object p0, p0, Ldxw;->a:Lbmv;

    .line 14
    .line 15
    invoke-direct {v0, v1, p0}, Ldxo;-><init>(Lliv;Lbmv;)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    new-instance v0, Ldyc;

    .line 20
    .line 21
    check-cast p0, Ldxy;

    .line 22
    .line 23
    iget-object v1, p0, Ldxy;->a:Ljava/lang/Object;

    .line 24
    .line 25
    iget-object v2, p0, Ldxy;->b:Ljava/lang/Object;

    .line 26
    .line 27
    iget-object v3, p0, Ldxy;->c:Ljava/lang/Object;

    .line 28
    .line 29
    iget-object v4, p0, Ldxy;->e:Ljava/lang/Object;

    .line 30
    .line 31
    iget-object v5, p0, Ldxy;->f:Ljava/lang/Object;

    .line 32
    .line 33
    iget-object v6, p0, Ldxy;->d:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast v5, Luww;

    .line 36
    .line 37
    check-cast v4, Luww;

    .line 38
    .line 39
    check-cast v3, Ldzu;

    .line 40
    .line 41
    check-cast v2, Ldzu;

    .line 42
    .line 43
    check-cast v1, Ldzu;

    .line 44
    .line 45
    invoke-direct/range {v0 .. v6}, Ldyc;-><init>(Ldzu;Ldzu;Ldzu;Luww;Luww;Lbmv;)V

    .line 46
    .line 47
    .line 48
    :goto_0
    return-object v0
.end method
