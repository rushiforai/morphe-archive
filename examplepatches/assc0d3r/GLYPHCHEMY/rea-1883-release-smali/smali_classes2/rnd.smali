.class public final Lrnd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ladby;Lvp;I)V
    .locals 0

    .line 1
    iput p3, p0, Lrnd;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lrnd;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p2, p0, Lrnd;->a:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Lrmx;Lrnh;I)V
    .locals 0

    .line 11
    iput p3, p0, Lrnd;->$cid:I

    iput-object p1, p0, Lrnd;->a:Ljava/lang/Object;

    iput-object p2, p0, Lrnd;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Lrnd;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    check-cast p1, Ljava/lang/Throwable;

    .line 6
    .line 7
    iget-object p1, p0, Lrnd;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast p1, Lvp;

    .line 10
    .line 11
    iget-object v0, p1, Lvp;->j:Ladby;

    .line 12
    .line 13
    iget-object p0, p0, Lrnd;->b:Ljava/lang/Object;

    .line 14
    .line 15
    invoke-static {p0, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-eqz p0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x0

    .line 22
    iput-object p0, p1, Lvp;->j:Ladby;

    .line 23
    .line 24
    :cond_0
    sget-object p0, Lactx;->a:Lactx;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    check-cast p1, Ljava/lang/Throwable;

    .line 28
    .line 29
    iget-object p1, p0, Lrnd;->a:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast p1, Lrmx;

    .line 32
    .line 33
    invoke-virtual {p1}, Lrmx;->a()Ladbr;

    .line 34
    .line 35
    .line 36
    iget-object p0, p0, Lrnd;->b:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast p0, Lrnh;

    .line 39
    .line 40
    invoke-virtual {p0}, Lrnh;->k()V

    .line 41
    .line 42
    .line 43
    sget-object p0, Lactx;->a:Lactx;

    .line 44
    .line 45
    :goto_0
    return-object p0
.end method
