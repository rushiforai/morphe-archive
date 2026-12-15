.class public final synthetic Lnwg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Lnwi;

.field public final synthetic b:Ljava/util/function/BiConsumer;


# direct methods
.method public synthetic constructor <init>(Lnwi;Ljava/util/function/BiConsumer;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnwg;->a:Lnwi;

    .line 5
    .line 6
    iput-object p2, p0, Lnwg;->b:Ljava/util/function/BiConsumer;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 4

    .line 1
    check-cast p1, Landroid/view/View;

    .line 2
    .line 3
    new-instance v0, Lnxk;

    .line 4
    .line 5
    new-instance v1, Ljzj;

    .line 6
    .line 7
    iget-object v2, p0, Lnwg;->a:Lnwi;

    .line 8
    .line 9
    const/16 v3, 0x12

    .line 10
    .line 11
    invoke-direct {v1, v2, v3}, Ljzj;-><init>(Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lnwg;->b:Ljava/util/function/BiConsumer;

    .line 15
    .line 16
    sget-object v2, Lduk;->b:Lduk;

    .line 17
    .line 18
    invoke-direct {v0, p1, v1, p0, v2}, Lnxk;-><init>(Landroid/view/View;Lwqz;Ljava/util/function/BiConsumer;Lduk;)V

    .line 19
    .line 20
    .line 21
    return-object v0
.end method
