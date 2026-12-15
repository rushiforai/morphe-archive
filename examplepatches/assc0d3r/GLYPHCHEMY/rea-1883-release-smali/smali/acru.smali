.class public final Lacru;
.super Lxzq;
.source "PG"


# instance fields
.field public final a:Lzwz;


# direct methods
.method public constructor <init>(Lzwz;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lxzq;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lacru;->a:Lzwz;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method protected final a()Ljava/lang/String;
    .locals 2

    .line 1
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "clientCall"

    .line 6
    .line 7
    iget-object p0, p0, Lacru;->a:Lzwz;

    .line 8
    .line 9
    invoke-virtual {v0, v1, p0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method protected final l()V
    .locals 2

    .line 1
    iget-object p0, p0, Lacru;->a:Lzwz;

    .line 2
    .line 3
    const-string v0, "GrpcFuture was cancelled"

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-virtual {p0, v0, v1}, Lzwz;->d(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method
