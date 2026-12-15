.class public final Lski;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lj$/time/Duration;

.field public static final b:Lj$/time/Duration;

.field public static final c:Lskw;

.field public static final d:Lskw;

.field public static final e:Lskw;

.field public static final f:Lskw;

.field public static final g:Lskw;

.field public static final h:Lskw;

.field public static final i:Lj$/time/Duration;

.field public static final j:Lj$/time/Duration;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-wide/16 v0, 0x32

    .line 2
    .line 3
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lski;->a:Lj$/time/Duration;

    .line 8
    .line 9
    const-wide/16 v0, 0x190

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lski;->b:Lj$/time/Duration;

    .line 16
    .line 17
    const-string v0, "und-Latn-x-password"

    .line 18
    .line 19
    invoke-static {v0}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lski;->c:Lskw;

    .line 24
    .line 25
    const-string v0, "und-Latn-x-password-ascii"

    .line 26
    .line 27
    invoke-static {v0}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    sput-object v0, Lski;->d:Lskw;

    .line 32
    .line 33
    const-string v0, "und-Latn-x-number"

    .line 34
    .line 35
    invoke-static {v0}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    sput-object v0, Lski;->e:Lskw;

    .line 40
    .line 41
    const-string v0, "und-Latn-x-number-password"

    .line 42
    .line 43
    invoke-static {v0}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    sput-object v0, Lski;->f:Lskw;

    .line 48
    .line 49
    const-string v0, "und-Latn-x-phone-number"

    .line 50
    .line 51
    invoke-static {v0}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    sput-object v0, Lski;->g:Lskw;

    .line 56
    .line 57
    const-string v0, "und-Latn-x-date-time"

    .line 58
    .line 59
    invoke-static {v0}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    sput-object v0, Lski;->h:Lskw;

    .line 64
    .line 65
    const-wide/16 v0, 0x12c

    .line 66
    .line 67
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    sput-object v0, Lski;->i:Lj$/time/Duration;

    .line 72
    .line 73
    const-wide/16 v0, 0x3

    .line 74
    .line 75
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    sput-object v0, Lski;->j:Lj$/time/Duration;

    .line 80
    .line 81
    return-void
.end method
