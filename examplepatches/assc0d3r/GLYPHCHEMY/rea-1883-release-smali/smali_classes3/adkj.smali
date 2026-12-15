.class public final Ladkj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacvx;
.implements Lacwp;


# instance fields
.field private final a:Lacvx;

.field private final b:Lacwc;


# direct methods
.method public constructor <init>(Lacvx;Lacwc;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ladkj;->a:Lacvx;

    .line 5
    .line 6
    iput-object p2, p0, Ladkj;->b:Lacwc;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final dm()Lacwc;
    .locals 0

    .line 1
    iget-object p0, p0, Ladkj;->b:Lacwc;

    .line 2
    .line 3
    return-object p0
.end method

.method public final dn()Ljava/lang/StackTraceElement;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final do()Lacwp;
    .locals 1

    .line 1
    iget-object p0, p0, Ladkj;->a:Lacvx;

    .line 2
    .line 3
    instance-of v0, p0, Lacwp;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, Lacwp;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return-object p0
.end method

.method public final dp(Ljava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p0, p0, Ladkj;->a:Lacvx;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
