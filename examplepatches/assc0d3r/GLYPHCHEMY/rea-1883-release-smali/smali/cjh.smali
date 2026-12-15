.class public final Lcjh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladhd;


# instance fields
.field final synthetic a:Ladhd;

.field final synthetic b:Lcig;

.field final synthetic c:Z

.field final synthetic d:Lacxs;


# direct methods
.method public constructor <init>(Ladhd;Lcig;ZLacxs;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcjh;->a:Ladhd;

    .line 2
    .line 3
    iput-object p2, p0, Lcjh;->b:Lcig;

    .line 4
    .line 5
    iput-boolean p3, p0, Lcjh;->c:Z

    .line 6
    .line 7
    iput-object p4, p0, Lcjh;->d:Lacxs;

    .line 8
    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final jS(Ladhe;Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    iget-object v0, p0, Lcjh;->b:Lcig;

    .line 2
    .line 3
    iget-boolean v1, p0, Lcjh;->c:Z

    .line 4
    .line 5
    new-instance v2, Lcjg;

    .line 6
    .line 7
    iget-object v3, p0, Lcjh;->d:Lacxs;

    .line 8
    .line 9
    invoke-direct {v2, p1, v0, v1, v3}, Lcjg;-><init>(Ladhe;Lcig;ZLacxs;)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lcjh;->a:Ladhd;

    .line 13
    .line 14
    invoke-interface {p0, v2, p2}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    sget-object p1, Lacwf;->a:Lacwf;

    .line 19
    .line 20
    if-eq p0, p1, :cond_0

    .line 21
    .line 22
    sget-object p0, Lactx;->a:Lactx;

    .line 23
    .line 24
    :cond_0
    return-object p0
.end method
