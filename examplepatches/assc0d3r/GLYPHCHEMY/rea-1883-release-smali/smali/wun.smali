.class final Lwun;
.super Lwte;
.source "PG"


# instance fields
.field a:Lwus;

.field b:Lwus;


# direct methods
.method public constructor <init>(Lwup;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lwte;-><init>()V

    .line 5
    .line 6
    .line 7
    iput-object p0, p0, Lwun;->a:Lwus;

    .line 8
    .line 9
    iput-object p0, p0, Lwun;->b:Lwus;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final c()J
    .locals 2

    .line 1
    const-wide v0, 0x7fffffffffffffffL

    .line 2
    .line 3
    .line 4
    .line 5
    .line 6
    return-wide v0
.end method

.method public final g()Lwus;
    .locals 0

    .line 1
    iget-object p0, p0, Lwun;->a:Lwus;

    .line 2
    .line 3
    return-object p0
.end method

.method public final i()Lwus;
    .locals 0

    .line 1
    iget-object p0, p0, Lwun;->b:Lwus;

    .line 2
    .line 3
    return-object p0
.end method

.method public final m(Lwus;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lwun;->a:Lwus;

    .line 2
    .line 3
    return-void
.end method

.method public final o(Lwus;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lwun;->b:Lwus;

    .line 2
    .line 3
    return-void
.end method

.method public final q(J)V
    .locals 0

    .line 1
    return-void
.end method
