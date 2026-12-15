.class public final Lpio;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lycb;

.field public final b:Lxaf;

.field public c:Lqzl;

.field public d:Z


# direct methods
.method public constructor <init>(Lycb;Lxaf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpio;->a:Lycb;

    .line 5
    .line 6
    iput-object p2, p0, Lpio;->b:Lxaf;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method final a(Lqzm;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lpio;->c:Lqzl;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const v1, 0x7f14097b

    .line 6
    .line 7
    .line 8
    const v2, 0x7f140918

    .line 9
    .line 10
    .line 11
    filled-new-array {v1, v2}, [I

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {p1, v0, v1}, Lqzm;->aj(Lqzl;[I)V

    .line 16
    .line 17
    .line 18
    const/4 p1, 0x0

    .line 19
    iput-object p1, p0, Lpio;->c:Lqzl;

    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lpio;->b:Lxaf;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxaf;->toString()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
