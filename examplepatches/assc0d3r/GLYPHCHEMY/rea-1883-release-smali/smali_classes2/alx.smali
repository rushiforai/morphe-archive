.class public final synthetic Lalx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loo;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lalx;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget p0, p0, Lalx;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p0, :cond_0

    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    if-eq p0, v1, :cond_1

    .line 8
    .line 9
    new-instance v0, Lawg;

    .line 10
    .line 11
    check-cast p1, Lalf;

    .line 12
    .line 13
    invoke-direct {v0, p1}, Lawg;-><init>(Lalf;)V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    check-cast p1, Ljava/util/List;

    .line 18
    .line 19
    sget p0, Lame;->f:I

    .line 20
    .line 21
    :cond_1
    :goto_0
    return-object v0
.end method
