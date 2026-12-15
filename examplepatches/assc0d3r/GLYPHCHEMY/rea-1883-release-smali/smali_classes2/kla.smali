.class final Lkla;
.super Lrjg;
.source "PG"


# instance fields
.field final synthetic a:Lklb;


# direct methods
.method public constructor <init>(Lklb;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkla;->a:Lklb;

    .line 5
    .line 6
    invoke-direct {p0}, Lrjg;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final c(Lrjh;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lkla;->a:Lklb;

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    const/4 v0, 0x1

    .line 5
    invoke-virtual {p0, p1, v0}, Lklb;->f(IZ)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final d()V
    .locals 2

    .line 1
    iget-object p0, p0, Lkla;->a:Lklb;

    .line 2
    .line 3
    const/4 v0, 0x3

    .line 4
    const/4 v1, 0x0

    .line 5
    invoke-virtual {p0, v0, v1}, Lklb;->f(IZ)V

    .line 6
    .line 7
    .line 8
    return-void
.end method
