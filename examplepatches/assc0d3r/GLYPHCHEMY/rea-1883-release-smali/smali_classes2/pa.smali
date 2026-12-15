.class public final Lpa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbdk;


# instance fields
.field final synthetic a:Ladci;

.field final synthetic b:I

.field final synthetic c:Lpb;

.field final synthetic d:Lwr;


# direct methods
.method public constructor <init>(Ladci;Lwr;ILpb;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lpa;->a:Ladci;

    .line 2
    .line 3
    iput-object p2, p0, Lpa;->d:Lwr;

    .line 4
    .line 5
    iput p3, p0, Lpa;->b:I

    .line 6
    .line 7
    iput-object p4, p0, Lpa;->c:Lpb;

    .line 8
    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Lbdi;)Ljava/lang/Object;
    .locals 6

    .line 1
    iget-object v3, p0, Lpa;->d:Lwr;

    .line 2
    .line 3
    iget v4, p0, Lpa;->b:I

    .line 4
    .line 5
    new-instance v0, Loz;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    iget-object v5, p0, Lpa;->c:Lpb;

    .line 9
    .line 10
    move-object v1, p1

    .line 11
    invoke-direct/range {v0 .. v5}, Loz;-><init>(Lbdi;Lacvx;Lwr;ILpb;)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lpa;->a:Ladci;

    .line 15
    .line 16
    const/4 p1, 0x0

    .line 17
    const/4 v1, 0x3

    .line 18
    invoke-static {p0, v2, p1, v0, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method
