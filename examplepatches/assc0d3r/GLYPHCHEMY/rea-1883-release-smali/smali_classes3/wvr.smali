.class public final Lwvr;
.super Ljava/util/AbstractCollection;
.source "PG"


# instance fields
.field final synthetic a:Lwvs;


# direct methods
.method public constructor <init>(Lwvs;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwvr;->a:Lwvs;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/util/AbstractCollection;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final clear()V
    .locals 0

    .line 1
    iget-object p0, p0, Lwvr;->a:Lwvs;

    .line 2
    .line 3
    invoke-virtual {p0}, Lwvs;->j()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final contains(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lwvr;->a:Lwvs;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lwvs;->n(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final iterator()Ljava/util/Iterator;
    .locals 1

    .line 1
    new-instance v0, Lwux;

    .line 2
    .line 3
    iget-object p0, p0, Lwvr;->a:Lwvs;

    .line 4
    .line 5
    check-cast p0, Lwvl;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lwux;-><init>(Lwvl;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method

.method public final size()I
    .locals 0

    .line 1
    iget-object p0, p0, Lwvr;->a:Lwvs;

    .line 2
    .line 3
    check-cast p0, Lwvl;

    .line 4
    .line 5
    iget p0, p0, Lwvl;->b:I

    .line 6
    .line 7
    return p0
.end method
