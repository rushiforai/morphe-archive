.class public final Lesi;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:D = 0.01980262729617973


# direct methods
.method static constructor <clinit>()V
    .locals 0

    .line 1
    return-void
.end method

.method public static a(J)J
    .locals 3

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmp-long v2, p0, v0

    .line 4
    .line 5
    if-lez v2, :cond_0

    .line 6
    .line 7
    long-to-double p0, p0

    .line 8
    const-wide/high16 v0, 0x4024000000000000L    # 10.0

    .line 9
    .line 10
    add-double/2addr p0, v0

    .line 11
    invoke-static {p0, p1}, Ljava/lang/Math;->log(D)D

    .line 12
    .line 13
    .line 14
    move-result-wide p0

    .line 15
    sget-wide v0, Lesi;->a:D

    .line 16
    .line 17
    div-double/2addr p0, v0

    .line 18
    const-wide v0, -0x3fa3c00000000000L    # -113.0

    .line 19
    .line 20
    .line 21
    .line 22
    .line 23
    add-double/2addr p0, v0

    .line 24
    invoke-static {p0, p1}, Ljava/lang/Math;->round(D)J

    .line 25
    .line 26
    .line 27
    move-result-wide p0

    .line 28
    long-to-double p0, p0

    .line 29
    const-wide v0, 0x405c400000000000L    # 113.0

    .line 30
    .line 31
    .line 32
    .line 33
    .line 34
    add-double/2addr p0, v0

    .line 35
    const-wide v0, 0x3ff051eb851eb852L    # 1.02

    .line 36
    .line 37
    .line 38
    .line 39
    .line 40
    invoke-static {v0, v1, p0, p1}, Ljava/lang/Math;->pow(DD)D

    .line 41
    .line 42
    .line 43
    move-result-wide p0

    .line 44
    const-wide/high16 v0, -0x3fdc000000000000L    # -10.0

    .line 45
    .line 46
    add-double/2addr p0, v0

    .line 47
    invoke-static {p0, p1}, Ljava/lang/Math;->round(D)J

    .line 48
    .line 49
    .line 50
    move-result-wide v0

    .line 51
    :cond_0
    return-wide v0
.end method
