.class public final Lyqn;
.super Lcom/google/fcp/client/http/HttpClientForNative;
.source "PG"


# instance fields
.field public final a:Llwj;

.field private final b:Lyum;


# direct methods
.method public constructor <init>(Lyum;Llwj;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lcom/google/fcp/client/http/HttpClientForNative;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lyqn;->b:Lyum;

    .line 5
    .line 6
    iput-object p2, p0, Lyqn;->a:Llwj;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final close()V
    .locals 0

    .line 1
    return-void
.end method

.method public final bridge synthetic enqueueRequest([B)Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;
    .locals 2

    .line 1
    new-instance v0, Lugc;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-direct {v0, p0, p1, v1}, Lugc;-><init>(Ljava/lang/Object;[BI)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lyqn;->b:Lyum;

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Lyum;->d(Lyqk;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lyqs;

    .line 14
    .line 15
    return-object p0
.end method

.method public final performRequests([Ljava/lang/Object;)[B
    .locals 2

    .line 1
    new-instance v0, Llvb;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, p1, v1}, Llvb;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lyqn;->b:Lyum;

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Lyum;->d(Lyqk;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, [B

    .line 14
    .line 15
    return-object p0
.end method
