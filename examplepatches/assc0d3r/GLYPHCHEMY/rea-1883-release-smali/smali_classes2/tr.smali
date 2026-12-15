.class public final Ltr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laof;


# instance fields
.field final synthetic a:Luj;

.field final synthetic b:I

.field final synthetic c:I


# direct methods
.method public constructor <init>(Luj;II)V
    .locals 0

    .line 1
    iput-object p1, p0, Ltr;->a:Luj;

    .line 2
    .line 3
    iput p2, p0, Ltr;->b:I

    .line 4
    .line 5
    iput p3, p0, Ltr;->c:I

    .line 6
    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 6

    .line 1
    iget-object v2, p0, Ltr;->a:Luj;

    .line 2
    .line 3
    iget v3, p0, Ltr;->b:I

    .line 4
    .line 5
    iget v4, p0, Ltr;->c:I

    .line 6
    .line 7
    iget-object p0, v2, Luj;->h:Laalt;

    .line 8
    .line 9
    iget-object v1, p0, Laalt;->b:Ljava/lang/Object;

    .line 10
    .line 11
    new-instance v0, Ltq;

    .line 12
    .line 13
    const/4 v5, 0x1

    .line 14
    invoke-direct/range {v0 .. v5}, Ltq;-><init>(Ladci;Luj;III)V

    .line 15
    .line 16
    .line 17
    invoke-static {v0}, Lbou;->C(Lbdk;)Lycb;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method public final b()Lycb;
    .locals 6

    .line 1
    iget-object v2, p0, Ltr;->a:Luj;

    .line 2
    .line 3
    iget v3, p0, Ltr;->b:I

    .line 4
    .line 5
    iget v4, p0, Ltr;->c:I

    .line 6
    .line 7
    iget-object p0, v2, Luj;->h:Laalt;

    .line 8
    .line 9
    iget-object v1, p0, Laalt;->b:Ljava/lang/Object;

    .line 10
    .line 11
    new-instance v0, Ltq;

    .line 12
    .line 13
    const/4 v5, 0x0

    .line 14
    invoke-direct/range {v0 .. v5}, Ltq;-><init>(Ladci;Luj;III)V

    .line 15
    .line 16
    .line 17
    invoke-static {v0}, Lbou;->C(Lbdk;)Lycb;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method
