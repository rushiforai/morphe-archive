.class public final Ladag;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladah;


# instance fields
.field private final synthetic $cid:I

.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacxh;Lacxs;I)V
    .locals 0

    .line 1
    iput p3, p0, Ladag;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ladag;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ladag;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Ladah;Lacxs;I)V
    .locals 0

    .line 11
    iput p3, p0, Ladag;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ladag;->b:Ljava/lang/Object;

    iput-object p2, p0, Ladag;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a()Ljava/util/Iterator;
    .locals 2

    .line 1
    iget v0, p0, Ladag;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    new-instance v0, Ladam;

    .line 9
    .line 10
    invoke-direct {v0, p0}, Ladam;-><init>(Ladag;)V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    new-instance v0, Ladae;

    .line 15
    .line 16
    invoke-direct {v0, p0}, Ladae;-><init>(Ladag;)V

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_1
    new-instance v0, Ladaf;

    .line 21
    .line 22
    invoke-direct {v0, p0}, Ladaf;-><init>(Ladag;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    return-object v0
.end method
