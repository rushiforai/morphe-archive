.class public final Lqlr;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lomh;

.field public static final b:Lomh;

.field public static final c:Lomh;

.field public static final d:Lomh;

.field public static final e:Lomh;

.field public static final f:Lomh;

.field public static final g:Lomh;

.field public static final h:Lomh;

.field public static final i:Lomh;

.field public static final j:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const-string v0, "config_gesture_typing"

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lqlr;->a:Lomh;

    .line 9
    .line 10
    const-string v0, "min_tap_gesture_interval"

    .line 11
    .line 12
    const-wide/16 v1, 0x0

    .line 13
    .line 14
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    sput-object v0, Lqlr;->b:Lomh;

    .line 19
    .line 20
    const-string v0, "key_edge_distance_threshold"

    .line 21
    .line 22
    const-wide/16 v3, 0x0

    .line 23
    .line 24
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    sput-object v0, Lqlr;->c:Lomh;

    .line 29
    .line 30
    const-string v0, "gesture_distance_threshold"

    .line 31
    .line 32
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    sput-object v0, Lqlr;->d:Lomh;

    .line 37
    .line 38
    const-string v0, "min_gesture_time_threshold"

    .line 39
    .line 40
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    sput-object v0, Lqlr;->e:Lomh;

    .line 45
    .line 46
    const-string v0, "min_gesture_distance_threshold"

    .line 47
    .line 48
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    sput-object v0, Lqlr;->f:Lomh;

    .line 53
    .line 54
    const-string v0, "log_raw_gesture_data"

    .line 55
    .line 56
    const/4 v1, 0x0

    .line 57
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    sput-object v0, Lqlr;->g:Lomh;

    .line 62
    .line 63
    const-string v0, "gesture_start_non_char_key_allowance_zone_size_mm"

    .line 64
    .line 65
    const-wide v2, 0x7fefffffffffffffL    # Double.MAX_VALUE

    .line 66
    .line 67
    .line 68
    .line 69
    .line 70
    invoke-static {v0, v2, v3}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    sput-object v0, Lqlr;->h:Lomh;

    .line 75
    .line 76
    const-string v0, "fix_gesture_during_window_animation"

    .line 77
    .line 78
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    sput-object v0, Lqlr;->i:Lomh;

    .line 83
    .line 84
    const-string v0, "glide_first_down_tolerance"

    .line 85
    .line 86
    const-wide/16 v1, 0x2

    .line 87
    .line 88
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    sput-object v0, Lqlr;->j:Lomh;

    .line 93
    .line 94
    return-void
.end method
