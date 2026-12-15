.class final Ljtk;
.super La;
.source "PG"


# instance fields
.field final synthetic a:Ljto;


# direct methods
.method public constructor <init>(Ljto;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljtk;->a:Ljto;

    .line 5
    .line 6
    const/4 p1, 0x0

    .line 7
    invoke-direct {p0, p1}, La;-><init>([B)V

    .line 8
    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final bp(II)V
    .locals 2

    .line 1
    iget-object p0, p0, Ljtk;->a:Ljto;

    .line 2
    .line 3
    iget-object v0, p0, Ljto;->n:Ljtn;

    .line 4
    .line 5
    sget-object v1, Ljtn;->d:Ljtn;

    .line 6
    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    iget-boolean v0, p0, Ljto;->s:Z

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Ljto;->g:Lreh;

    .line 14
    .line 15
    invoke-virtual {v0}, Lreh;->X()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-nez v0, :cond_0

    .line 20
    .line 21
    iget-object p0, p0, Ljto;->v:Lgzz;

    .line 22
    .line 23
    if-eqz p0, :cond_0

    .line 24
    .line 25
    invoke-virtual {p0, p1, p2}, Lgzz;->e(II)V

    .line 26
    .line 27
    .line 28
    :cond_0
    return-void
.end method
