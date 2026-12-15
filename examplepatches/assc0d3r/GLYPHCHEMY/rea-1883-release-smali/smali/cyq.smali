.class final Lcyq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field final synthetic a:Lcvx;

.field final synthetic b:Lycb;


# direct methods
.method public constructor <init>(Lcvx;Lycb;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcyq;->a:Lcvx;

    .line 2
    .line 3
    iput-object p2, p0, Lcyq;->b:Lycb;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    check-cast p1, Ljava/lang/Throwable;

    .line 2
    .line 3
    instance-of v0, p1, Lcyf;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lcyq;->a:Lcvx;

    .line 8
    .line 9
    check-cast p1, Lcyf;

    .line 10
    .line 11
    iget p1, p1, Lcyf;->a:I

    .line 12
    .line 13
    invoke-virtual {v0, p1}, Lcvx;->i(I)V

    .line 14
    .line 15
    .line 16
    :cond_0
    iget-object p0, p0, Lcyq;->b:Lycb;

    .line 17
    .line 18
    const/4 p1, 0x0

    .line 19
    invoke-interface {p0, p1}, Lycb;->cancel(Z)Z

    .line 20
    .line 21
    .line 22
    sget-object p0, Lactx;->a:Lactx;

    .line 23
    .line 24
    return-object p0
.end method
