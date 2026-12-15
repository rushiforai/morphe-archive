.class final Lhtv;
.super Lrjg;
.source "PG"


# instance fields
.field final synthetic a:Lhtw;


# direct methods
.method public constructor <init>(Lhtw;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhtv;->a:Lhtw;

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
    .locals 0

    .line 1
    iget-object p0, p0, Lhtv;->a:Lhtw;

    .line 2
    .line 3
    const/4 p1, 0x1

    .line 4
    iput-boolean p1, p0, Lhtw;->i:Z

    .line 5
    .line 6
    invoke-virtual {p0}, Lhtw;->l()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    iget-object p0, p0, Lhtv;->a:Lhtw;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    iput-boolean v0, p0, Lhtw;->i:Z

    .line 5
    .line 6
    invoke-virtual {p0}, Lhtw;->l()V

    .line 7
    .line 8
    .line 9
    return-void
.end method
