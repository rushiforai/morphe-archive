.class public final synthetic Liwb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Livc;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Laasx;


# direct methods
.method public synthetic constructor <init>(Laasx;I)V
    .locals 0

    .line 1
    iput p2, p0, Liwb;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liwb;->a:Laasx;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Ljava/lang/Object;)Lycb;
    .locals 1

    .line 1
    iget v0, p0, Liwb;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Lzxz;

    .line 6
    .line 7
    check-cast p2, Lzxw;

    .line 8
    .line 9
    iget-object p0, p0, Liwb;->a:Laasx;

    .line 10
    .line 11
    invoke-virtual {p0, p1, p2}, Laasx;->k(Ljava/lang/Object;Lzxw;)Lycb;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    check-cast p1, Lzyh;

    .line 17
    .line 18
    check-cast p2, Lzxw;

    .line 19
    .line 20
    iget-object p0, p0, Liwb;->a:Laasx;

    .line 21
    .line 22
    invoke-virtual {p0, p1, p2}, Laasx;->k(Ljava/lang/Object;Lzxw;)Lycb;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    :goto_0
    return-object p0
.end method
