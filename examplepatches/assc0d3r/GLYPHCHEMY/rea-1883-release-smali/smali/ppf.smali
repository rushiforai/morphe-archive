.class final Lppf;
.super Lpom;
.source "PG"


# instance fields
.field final synthetic a:Lppl;


# direct methods
.method public constructor <init>(Lppl;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lppf;->a:Lppl;

    .line 5
    .line 6
    invoke-direct {p0}, Lpom;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final D()Lqhw;
    .locals 0

    .line 1
    iget-object p0, p0, Lppf;->a:Lppl;

    .line 2
    .line 3
    iget-object p0, p0, Lppl;->b:Lqhw;

    .line 4
    .line 5
    return-object p0
.end method

.method public final E()Lqxf;
    .locals 0

    .line 1
    iget-object p0, p0, Lppf;->a:Lppl;

    .line 2
    .line 3
    iget-object p0, p0, Lppl;->h:Ljava/util/function/Supplier;

    .line 4
    .line 5
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Lqxf;

    .line 10
    .line 11
    return-object p0
.end method

.method public final O(Lojj;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lppf;->a:Lppl;

    .line 2
    .line 3
    iget-object p0, p0, Lppl;->a:Lppk;

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lppk;->d(Lojj;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final dB()Lmrd;
    .locals 0

    .line 1
    iget-object p0, p0, Lppf;->a:Lppl;

    .line 2
    .line 3
    iget-object p0, p0, Lppl;->g:Ljava/util/function/Supplier;

    .line 4
    .line 5
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Lmrd;

    .line 10
    .line 11
    return-object p0
.end method
