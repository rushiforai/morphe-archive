.class public final Lvbh;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:F

.field public final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(F)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Lvbh;->a:F

    .line 5
    .line 6
    new-instance v0, Lbbd;

    .line 7
    .line 8
    invoke-direct {v0}, Lbbd;-><init>()V

    .line 9
    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    cmpg-float v2, p1, v1

    .line 13
    .line 14
    if-gez v2, :cond_0

    .line 15
    .line 16
    const-string v2, "Damping ratio must be non-negative"

    .line 17
    .line 18
    invoke-static {v2}, Lbbc;->b(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    :cond_0
    iput p1, v0, Lbbd;->c:F

    .line 22
    .line 23
    invoke-virtual {v0}, Lbbd;->a()F

    .line 24
    .line 25
    .line 26
    move-result p1

    .line 27
    cmpg-float p1, p1, v1

    .line 28
    .line 29
    if-gtz p1, :cond_1

    .line 30
    .line 31
    const-string p1, "Spring stiffness constant must be positive."

    .line 32
    .line 33
    invoke-static {p1}, Lbbc;->b(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    :cond_1
    const-wide v1, 0x402c48c6001f0ac0L    # 14.142135623730951

    .line 37
    .line 38
    .line 39
    .line 40
    .line 41
    iput-wide v1, v0, Lbbd;->b:D

    .line 42
    .line 43
    iput-object v0, p0, Lvbh;->b:Ljava/lang/Object;

    .line 44
    .line 45
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;F)V
    .locals 0

    .line 47
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvbh;->b:Ljava/lang/Object;

    iput p2, p0, Lvbh;->a:F

    return-void
.end method

.method public constructor <init>(Ljava/util/Random;F)V
    .locals 2

    .line 48
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 v0, 0x0

    cmpl-float v0, p2, v0

    const/4 v1, 0x0

    if-ltz v0, :cond_0

    const/high16 v0, 0x3f800000    # 1.0f

    cmpg-float v0, p2, v0

    if-gtz v0, :cond_0

    const/4 v1, 0x1

    :cond_0
    const-string v0, "Sampling rate should be a floating number >= 0 and <= 1."

    invoke-static {v1, v0}, Lwcs;->bi(ZLjava/lang/Object;)V

    iput p2, p0, Lvbh;->a:F

    iput-object p1, p0, Lvbh;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([Lazs;F)V
    .locals 0

    .line 46
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvbh;->b:Ljava/lang/Object;

    iput p2, p0, Lvbh;->a:F

    return-void
.end method
