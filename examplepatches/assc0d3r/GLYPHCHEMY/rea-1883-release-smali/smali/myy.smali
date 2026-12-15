.class final Lmyy;
.super Lmvl;
.source "PG"


# instance fields
.field final synthetic a:Lmze;


# direct methods
.method public constructor <init>(Lmze;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmyy;->a:Lmze;

    .line 5
    .line 6
    invoke-direct {p0}, Lmvl;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final e(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lmyy;->a:Lmze;

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    iput-boolean p1, p0, Lmze;->m:Z

    .line 5
    .line 6
    invoke-virtual {p0, p1}, Lmuf;->A(Z)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final f(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lmyy;->a:Lmze;

    .line 2
    .line 3
    const/4 p1, 0x1

    .line 4
    iput-boolean p1, p0, Lmze;->m:Z

    .line 5
    .line 6
    const/4 p1, 0x0

    .line 7
    invoke-virtual {p0, p1}, Lmuf;->A(Z)V

    .line 8
    .line 9
    .line 10
    return-void
.end method
