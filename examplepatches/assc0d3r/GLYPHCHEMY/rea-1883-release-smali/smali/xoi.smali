.class Lxoi;
.super Lxoj;
.source "PG"


# instance fields
.field final a:I


# direct methods
.method public constructor <init>(I)V
    .locals 3

    .line 1
    invoke-direct {p0}, Lxoj;-><init>()V

    .line 2
    .line 3
    .line 4
    if-lez p1, :cond_0

    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 v0, 0x0

    .line 9
    :goto_0
    const-string v1, "%s (%s) must be > 0"

    .line 10
    .line 11
    const-string v2, "numAttempts"

    .line 12
    .line 13
    invoke-static {v0, v1, v2, p1}, Lwcs;->bp(ZLjava/lang/String;Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    iput p1, p0, Lxoi;->a:I

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a(I)Z
    .locals 3

    .line 1
    not-int v0, p1

    .line 2
    ushr-int/lit8 v0, v0, 0x1f

    .line 3
    .line 4
    const-string v1, "%s (%s) must be >= 0"

    .line 5
    .line 6
    const-string v2, "tries"

    .line 7
    .line 8
    invoke-static {v0, v1, v2, p1}, Lwcs;->bp(ZLjava/lang/String;Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    iget p0, p0, Lxoi;->a:I

    .line 12
    .line 13
    if-ge p1, p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 2

    .line 1
    instance-of v0, p1, Lxoi;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lxoi;

    .line 7
    .line 8
    iget p0, p0, Lxoi;->a:I

    .line 9
    .line 10
    iget p1, p1, Lxoi;->a:I

    .line 11
    .line 12
    if-ne p0, p1, :cond_0

    .line 13
    .line 14
    const/4 v1, 0x1

    .line 15
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 0

    .line 1
    iget p0, p0, Lxoi;->a:I

    .line 2
    .line 3
    return p0
.end method
