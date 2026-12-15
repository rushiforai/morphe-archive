.class final Lbif;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field a:F

.field b:F

.field c:I

.field d:I

.field final synthetic e:Lbig;


# direct methods
.method public constructor <init>(Lbig;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lbif;->e:Lbig;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const/high16 p1, 0x7fc00000    # Float.NaN

    .line 7
    .line 8
    iput p1, p0, Lbif;->a:F

    .line 9
    .line 10
    iput p1, p0, Lbif;->b:F

    .line 11
    .line 12
    const/4 p1, -0x1

    .line 13
    iput p1, p0, Lbif;->c:I

    .line 14
    .line 15
    iput p1, p0, Lbif;->d:I

    .line 16
    .line 17
    return-void
.end method
