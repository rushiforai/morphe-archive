.class public final Lkac;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lj$/time/Duration;

.field static final b:Lomh;

.field static final c:Lomh;

.field static final d:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-wide/16 v0, 0x3f

    .line 2
    .line 3
    invoke-static {v0, v1}, Lj$/time/Duration;->ofDays(J)Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkac;->a:Lj$/time/Duration;

    .line 8
    .line 9
    const-string v0, "training_cache_session_max_count"

    .line 10
    .line 11
    const-wide/16 v1, 0xbb8

    .line 12
    .line 13
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lkac;->b:Lomh;

    .line 18
    .line 19
    const-string v0, "training_cache_rambler_voice_data_max_count"

    .line 20
    .line 21
    const-wide/16 v1, 0x1f4

    .line 22
    .line 23
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Lkac;->c:Lomh;

    .line 28
    .line 29
    const-string v0, "training_cache_rambler_voice_data_max_total_file_size_bytes"

    .line 30
    .line 31
    const-wide/32 v1, 0x2000000

    .line 32
    .line 33
    .line 34
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    sput-object v0, Lkac;->d:Lomh;

    .line 39
    .line 40
    return-void
.end method
