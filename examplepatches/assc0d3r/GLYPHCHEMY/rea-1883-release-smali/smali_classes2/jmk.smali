.class final Ljmk;
.super La;
.source "PG"


# instance fields
.field final synthetic a:Lreh;

.field final synthetic b:Ljmo;


# direct methods
.method public constructor <init>(Ljmo;Lreh;)V
    .locals 0

    .line 1
    iput-object p2, p0, Ljmk;->a:Lreh;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljmk;->b:Ljmo;

    .line 7
    .line 8
    const/4 p1, 0x0

    .line 9
    invoke-direct {p0, p1}, La;-><init>([B)V

    .line 10
    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final bp(II)V
    .locals 2

    .line 1
    iget-object v0, p0, Ljmk;->b:Ljmo;

    .line 2
    .line 3
    iget-boolean v1, v0, Ljmo;->w:Z

    .line 4
    .line 5
    if-nez v1, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0}, Ljmo;->A()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Ljmk;->a:Lreh;

    .line 14
    .line 15
    invoke-virtual {p0}, Lreh;->X()Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-nez p0, :cond_0

    .line 20
    .line 21
    iget-object p0, v0, Ljmo;->n:Lgzz;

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
