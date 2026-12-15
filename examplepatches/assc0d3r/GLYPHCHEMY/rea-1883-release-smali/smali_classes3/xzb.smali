.class public final Lxzb;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic a:I

.field private static final b:Lj$/time/Duration;

.field private static final c:Lj$/time/Duration;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    const-wide/high16 v0, -0x8000000000000000L

    .line 2
    .line 3
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    const-wide/32 v2, 0x3b9ac9ff

    .line 7
    .line 8
    .line 9
    const-wide v4, 0x7fffffffffffffffL

    .line 10
    .line 11
    .line 12
    .line 13
    .line 14
    invoke-static {v4, v5, v2, v3}, Lj$/time/Duration;->ofSeconds(JJ)Lj$/time/Duration;

    .line 15
    .line 16
    .line 17
    invoke-static {v4, v5}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 18
    .line 19
    .line 20
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 21
    .line 22
    .line 23
    invoke-static {v4, v5}, Lxzb;->c(J)Lj$/time/Duration;

    .line 24
    .line 25
    .line 26
    invoke-static {v0, v1}, Lxzb;->c(J)Lj$/time/Duration;

    .line 27
    .line 28
    .line 29
    invoke-static {v4, v5}, Lj$/time/Duration;->ofNanos(J)Lj$/time/Duration;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    sput-object v2, Lxzb;->b:Lj$/time/Duration;

    .line 34
    .line 35
    invoke-static {v0, v1}, Lj$/time/Duration;->ofNanos(J)Lj$/time/Duration;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    sput-object v0, Lxzb;->c:Lj$/time/Duration;

    .line 40
    .line 41
    const-wide/high16 v0, 0x43e0000000000000L    # 9.223372036854776E18

    .line 42
    .line 43
    invoke-static {v0, v1}, Ljava/math/BigDecimal;->valueOf(D)Ljava/math/BigDecimal;

    .line 44
    .line 45
    .line 46
    const-wide/high16 v0, -0x3c20000000000000L    # -9.223372036854776E18

    .line 47
    .line 48
    invoke-static {v0, v1}, Ljava/math/BigDecimal;->valueOf(D)Ljava/math/BigDecimal;

    .line 49
    .line 50
    .line 51
    invoke-static {v4, v5}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    const-wide/32 v1, 0xf423f

    .line 56
    .line 57
    .line 58
    invoke-virtual {v0, v1, v2}, Lj$/time/Duration;->plusNanos(J)Lj$/time/Duration;

    .line 59
    .line 60
    .line 61
    return-void
.end method

.method public static a(Lj$/time/Duration;)J
    .locals 4

    .line 1
    invoke-virtual {p0}, Lj$/time/Duration;->getSeconds()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    const-wide v2, -0x8637bd05af6L

    .line 6
    .line 7
    .line 8
    .line 9
    .line 10
    cmp-long v0, v0, v2

    .line 11
    .line 12
    if-gez v0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Lj$/time/Duration;->getSeconds()J

    .line 15
    .line 16
    .line 17
    move-result-wide v0

    .line 18
    const-wide/16 v2, 0x1

    .line 19
    .line 20
    add-long/2addr v0, v2

    .line 21
    invoke-static {v0, v1}, Lswy;->l(J)J

    .line 22
    .line 23
    .line 24
    move-result-wide v0

    .line 25
    invoke-virtual {p0}, Lj$/time/Duration;->getNano()I

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    div-int/lit16 p0, p0, 0x3e8

    .line 30
    .line 31
    const v2, -0xf4240

    .line 32
    .line 33
    .line 34
    add-int/2addr p0, v2

    .line 35
    int-to-long v2, p0

    .line 36
    invoke-static {v0, v1, v2, v3}, La;->D(JJ)J

    .line 37
    .line 38
    .line 39
    move-result-wide v0

    .line 40
    goto :goto_0

    .line 41
    :cond_0
    invoke-virtual {p0}, Lj$/time/Duration;->getSeconds()J

    .line 42
    .line 43
    .line 44
    move-result-wide v0

    .line 45
    invoke-static {v0, v1}, Lswy;->l(J)J

    .line 46
    .line 47
    .line 48
    move-result-wide v0

    .line 49
    invoke-virtual {p0}, Lj$/time/Duration;->getNano()I

    .line 50
    .line 51
    .line 52
    move-result p0

    .line 53
    div-int/lit16 p0, p0, 0x3e8

    .line 54
    .line 55
    int-to-long v2, p0

    .line 56
    invoke-static {v0, v1, v2, v3}, La;->D(JJ)J

    .line 57
    .line 58
    .line 59
    move-result-wide v0

    .line 60
    :goto_0
    return-wide v0
.end method

.method public static b(Lj$/time/Duration;)J
    .locals 5

    .line 1
    sget-object v0, Lxzb;->b:Lj$/time/Duration;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const-wide v1, 0x7fffffffffffffffL

    .line 8
    .line 9
    .line 10
    .line 11
    .line 12
    if-gez v0, :cond_1

    .line 13
    .line 14
    sget-object v0, Lxzb;->c:Lj$/time/Duration;

    .line 15
    .line 16
    invoke-virtual {p0, v0}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    const-wide/high16 v3, -0x8000000000000000L

    .line 21
    .line 22
    if-lez v0, :cond_0

    .line 23
    .line 24
    :try_start_0
    invoke-virtual {p0}, Lj$/time/Duration;->toNanos()J

    .line 25
    .line 26
    .line 27
    move-result-wide v1
    :try_end_0
    .catch Ljava/lang/ArithmeticException; {:try_start_0 .. :try_end_0} :catch_0

    .line 28
    goto :goto_0

    .line 29
    :catch_0
    invoke-virtual {p0}, Lj$/time/Duration;->isNegative()Z

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    if-eqz p0, :cond_1

    .line 34
    .line 35
    :cond_0
    move-wide v1, v3

    .line 36
    :cond_1
    :goto_0
    return-wide v1
.end method

.method public static c(J)Lj$/time/Duration;
    .locals 1

    .line 1
    sget-object v0, Lj$/time/temporal/ChronoUnit;->MICROS:Lj$/time/temporal/ChronoUnit;

    .line 2
    .line 3
    invoke-static {p0, p1, v0}, Lj$/time/Duration;->of(JLj$/time/temporal/TemporalUnit;)Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
