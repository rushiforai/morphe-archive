.class public final Ltq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbdk;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ladci;

.field final synthetic b:Luj;

.field final synthetic c:I

.field final synthetic d:I


# direct methods
.method public constructor <init>(Ladci;Luj;III)V
    .locals 0

    .line 1
    iput p5, p0, Ltq;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Ltq;->a:Ladci;

    .line 4
    .line 5
    iput-object p2, p0, Ltq;->b:Luj;

    .line 6
    .line 7
    iput p3, p0, Ltq;->c:I

    .line 8
    .line 9
    iput p4, p0, Ltq;->d:I

    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Lbdi;)Ljava/lang/Object;
    .locals 12

    .line 1
    iget v0, p0, Ltq;->$cid:I

    .line 2
    .line 3
    iget v6, p0, Ltq;->d:I

    .line 4
    .line 5
    const/4 v9, 0x3

    .line 6
    const/4 v10, 0x0

    .line 7
    const/4 v11, 0x0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget v5, p0, Ltq;->c:I

    .line 11
    .line 12
    iget-object v4, p0, Ltq;->b:Luj;

    .line 13
    .line 14
    new-instance v1, Ltp;

    .line 15
    .line 16
    const/4 v7, 0x1

    .line 17
    const/4 v8, 0x0

    .line 18
    const/4 v3, 0x0

    .line 19
    move-object v2, p1

    .line 20
    invoke-direct/range {v1 .. v8}, Ltp;-><init>(Lbdi;Lacvx;Luj;III[B)V

    .line 21
    .line 22
    .line 23
    iget-object p0, p0, Ltq;->a:Ladci;

    .line 24
    .line 25
    invoke-static {p0, v11, v10, v1, v9}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    move-object v2, p1

    .line 31
    iget v5, p0, Ltq;->c:I

    .line 32
    .line 33
    iget-object v4, p0, Ltq;->b:Luj;

    .line 34
    .line 35
    new-instance v1, Ltp;

    .line 36
    .line 37
    const/4 v3, 0x0

    .line 38
    const/4 v7, 0x0

    .line 39
    invoke-direct/range {v1 .. v7}, Ltp;-><init>(Lbdi;Lacvx;Luj;III)V

    .line 40
    .line 41
    .line 42
    iget-object p0, p0, Ltq;->a:Ladci;

    .line 43
    .line 44
    invoke-static {p0, v11, v10, v1, v9}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    :goto_0
    return-object p0
.end method
