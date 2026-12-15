.class public final Lska;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lona;

.field public static final b:Lona;

.field public static final c:Lona;

.field public static final d:Lomh;

.field public static final e:Lomh;

.field public static final f:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "user_feature_cache_metric_processors_v2"

    .line 2
    .line 3
    sget-object v1, Labaq;->a:Labaq;

    .line 4
    .line 5
    invoke-static {v0, v1}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Lska;->a:Lona;

    .line 10
    .line 11
    const-string v0, "input_actions_processor_params"

    .line 12
    .line 13
    sget-object v1, Lshm;->a:Lshm;

    .line 14
    .line 15
    invoke-static {v0, v1}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sput-object v0, Lska;->b:Lona;

    .line 20
    .line 21
    const-string v0, "input_actions_processor_params_v2"

    .line 22
    .line 23
    sget-object v1, Lshn;->a:Lshn;

    .line 24
    .line 25
    invoke-static {v0, v1}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    sput-object v0, Lska;->c:Lona;

    .line 30
    .line 31
    const-string v0, "use_input_actions_processor_params_v2"

    .line 32
    .line 33
    const/4 v1, 0x0

    .line 34
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    sput-object v0, Lska;->d:Lomh;

    .line 39
    .line 40
    const-string v0, "input_action_byte_size_limit_for_ufc"

    .line 41
    .line 42
    const-wide/16 v2, 0x0

    .line 43
    .line 44
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    sput-object v0, Lska;->e:Lomh;

    .line 49
    .line 50
    const-string v0, "track_user_feature_stats"

    .line 51
    .line 52
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    sput-object v0, Lska;->f:Lomh;

    .line 57
    .line 58
    return-void
.end method
