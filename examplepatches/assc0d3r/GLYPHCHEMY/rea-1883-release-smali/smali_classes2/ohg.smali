.class public abstract Lohg;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field final g:J


# direct methods
.method public constructor <init>(J)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-wide p1, p0, Lohg;->g:J

    .line 5
    .line 6
    return-void
.end method

.method static c(III)J
    .locals 6

    .line 1
    int-to-long v0, p2

    .line 2
    int-to-long p1, p1

    .line 3
    int-to-long v2, p0

    .line 4
    const-wide/32 v4, 0xffff

    .line 5
    .line 6
    .line 7
    and-long/2addr p1, v4

    .line 8
    const/16 p0, 0x20

    .line 9
    .line 10
    shl-long/2addr v2, p0

    .line 11
    const/16 p0, 0x10

    .line 12
    .line 13
    shl-long/2addr p1, p0

    .line 14
    or-long/2addr v2, p1

    .line 15
    and-long/2addr v0, v4

    .line 16
    or-long/2addr v2, v0

    .line 17
    return-wide v2
.end method


# virtual methods
.method public abstract a()I
.end method

.method public equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lohg;

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    iget-wide v1, p0, Lohg;->g:J

    .line 9
    .line 10
    check-cast p1, Lohg;

    .line 11
    .line 12
    iget-wide p0, p1, Lohg;->g:J

    .line 13
    .line 14
    cmp-long p0, v1, p0

    .line 15
    .line 16
    if-eqz p0, :cond_1

    .line 17
    .line 18
    :cond_0
    const/4 v0, 0x0

    .line 19
    :cond_1
    return v0
.end method

.method public hashCode()I
    .locals 2

    .line 1
    iget-wide v0, p0, Lohg;->g:J

    .line 2
    .line 3
    invoke-static {v0, v1}, La;->j(J)I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
