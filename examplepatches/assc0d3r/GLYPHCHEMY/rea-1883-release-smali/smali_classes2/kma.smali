.class final Lkma;
.super Lmtp;
.source "PG"


# instance fields
.field final synthetic a:Lkmb;


# direct methods
.method public constructor <init>(Lkmb;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkma;->a:Lkmb;

    .line 5
    .line 6
    invoke-direct {p0}, Lmtp;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Lmsa;Lmsa;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    iget-object p1, p0, Lkma;->a:Lkmb;

    .line 6
    .line 7
    invoke-virtual {p1}, Lhec;->X()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p1}, Lhec;->ab()Loki;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-virtual {p0}, Loki;->M()V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-object p0, p0, Lkma;->a:Lkmb;

    .line 22
    .line 23
    iput-object p2, p0, Lkmb;->A:Lmsa;

    .line 24
    .line 25
    :goto_0
    return-void
.end method
