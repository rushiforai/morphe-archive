.class final Lizm;
.super Lojx;
.source "PG"


# instance fields
.field final synthetic a:Lizn;


# direct methods
.method public constructor <init>(Lizn;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lizm;->a:Lizn;

    .line 5
    .line 6
    invoke-direct {p0}, Lojx;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final c(Ljava/lang/Class;Ljava/lang/Class;)V
    .locals 1

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    iget-object p1, p0, Lizm;->a:Lizn;

    .line 4
    .line 5
    iget-object v0, p1, Lizn;->a:Ljava/lang/Class;

    .line 6
    .line 7
    invoke-virtual {v0, p2}, Ljava/lang/Class;->isAssignableFrom(Ljava/lang/Class;)Z

    .line 8
    .line 9
    .line 10
    move-result p2

    .line 11
    if-eqz p2, :cond_0

    .line 12
    .line 13
    invoke-virtual {p1}, Lmvt;->u()V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    iget-object p0, p0, Lizm;->a:Lizn;

    .line 18
    .line 19
    invoke-virtual {p0}, Lmvt;->t()V

    .line 20
    .line 21
    .line 22
    :goto_0
    return-void
.end method
