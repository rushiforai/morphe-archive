.class public final synthetic Lrmt;
.super Lacyn;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 7

    .line 17
    iput p2, p0, Lrmt;->$cid:I

    const-class v3, Lrmv;

    const-string v5, "releaseRemoteHostAndCleanup(Lcom/google/android/apps/miphone/astrea/supericon/aidl/ISuperIconUi;I)V"

    const/4 v6, 0x0

    const/4 v1, 0x2

    const-string v4, "releaseRemoteHostAndCleanup"

    move-object v0, p0

    move-object v2, p1

    invoke-direct/range {v0 .. v6}, Lacyn;-><init>(ILjava/lang/Object;Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;I)V

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;I[B)V
    .locals 7

    .line 1
    iput p2, p0, Lrmt;->$cid:I

    .line 2
    .line 3
    const-class v3, Lcii;

    .line 4
    .line 5
    const-string v5, "compatTransactionCoroutineExecute(Landroidx/room/RoomDatabase;Lkotlin/jvm/functions/Function1;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;"

    .line 6
    .line 7
    const/4 v6, 0x1

    .line 8
    const/4 v1, 0x2

    .line 9
    const-string v4, "compatTransactionCoroutineExecute"

    .line 10
    .line 11
    move-object v0, p0

    .line 12
    move-object v2, p1

    .line 13
    invoke-direct/range {v0 .. v6}, Lacyn;-><init>(ILjava/lang/Object;Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;I)V

    .line 14
    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Lrmt;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lrmt;->c:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast p1, Lacxs;

    .line 8
    .line 9
    check-cast p2, Lacvx;

    .line 10
    .line 11
    check-cast p0, Lcig;

    .line 12
    .line 13
    invoke-static {p0, p1, p2}, Lcii;->b(Lcig;Lacxs;Lacvx;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    check-cast p1, Lkvz;

    .line 19
    .line 20
    check-cast p2, Ljava/lang/Number;

    .line 21
    .line 22
    invoke-virtual {p2}, Ljava/lang/Number;->intValue()I

    .line 23
    .line 24
    .line 25
    move-result p2

    .line 26
    const-string v0, "p0"

    .line 27
    .line 28
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    iget-object p0, p0, Lrmt;->c:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast p0, Lrmv;

    .line 34
    .line 35
    invoke-virtual {p0, p1, p2}, Lrmv;->l(Lkvz;I)V

    .line 36
    .line 37
    .line 38
    sget-object p0, Lactx;->a:Lactx;

    .line 39
    .line 40
    :goto_0
    return-object p0
.end method
