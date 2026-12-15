.class public final Ltqz;
.super Lbwc;
.source "PG"


# instance fields
.field final synthetic b:Ltrb;


# direct methods
.method public constructor <init>(Ltrb;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltqz;->b:Ltrb;

    .line 5
    .line 6
    invoke-direct {p0}, Lbwc;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a()F
    .locals 0

    .line 1
    iget-object p0, p0, Ltqz;->b:Ltrb;

    .line 2
    .line 3
    iget p0, p0, Ltrb;->d:I

    .line 4
    .line 5
    int-to-float p0, p0

    .line 6
    return p0
.end method

.method public final b(F)V
    .locals 1

    .line 1
    iget-object p0, p0, Ltqz;->b:Ltrb;

    .line 2
    .line 3
    iget v0, p0, Ltrb;->d:I

    .line 4
    .line 5
    int-to-float v0, v0

    .line 6
    sub-float/2addr p1, v0

    .line 7
    float-to-int p1, p1

    .line 8
    invoke-virtual {p0, p1}, Ltrb;->j(I)V

    .line 9
    .line 10
    .line 11
    return-void
.end method
