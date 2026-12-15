.class public final Lrxu;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lomh;

.field public static final b:Lomh;

.field public static final c:Lomh;

.field public static final d:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "enable_training_cache_metrics_processors"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lrxu;->a:Lomh;

    .line 9
    .line 10
    const-string v0, "enable_materializer_manager"

    .line 11
    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lrxu;->b:Lomh;

    .line 17
    .line 18
    const-string v0, "enable_training_cache_coded_input_aliasing"

    .line 19
    .line 20
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    sput-object v0, Lrxu;->c:Lomh;

    .line 25
    .line 26
    const-string v0, "confidential_compute_event_time_feature_name"

    .line 27
    .line 28
    const-string v1, "confidential_compute_event_time"

    .line 29
    .line 30
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    sput-object v0, Lrxu;->d:Lomh;

    .line 35
    .line 36
    return-void
.end method
