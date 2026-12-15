.class public final Lqsq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqhz;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Lqhs;

.field private final c:Lqia;

.field private final d:Lpjh;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/perfetto/PerfettoTriggerMetricsProcessor"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqsq;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqhs;)V
    .locals 1

    .line 1
    new-instance v0, Lpjh;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lqsq;->d:Lpjh;

    .line 10
    .line 11
    iput-object p1, p0, Lqsq;->b:Lqhs;

    .line 12
    .line 13
    new-instance p1, Lqsr;

    .line 14
    .line 15
    invoke-direct {p1, p0}, Lqsr;-><init>(Lqsq;)V

    .line 16
    .line 17
    .line 18
    iput-object p1, p0, Lqsq;->c:Lqia;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic b()V
    .locals 0

    .line 1
    return-void
.end method

.method public final c()V
    .locals 11

    .line 1
    iget-object v0, p0, Lqsq;->c:Lqia;

    .line 2
    .line 3
    check-cast v0, Lqhj;

    .line 4
    .line 5
    iget-object v0, v0, Lqhj;->b:Lqic;

    .line 6
    .line 7
    instance-of v1, v0, Lqsv;

    .line 8
    .line 9
    const-string v8, "PerfettoTriggerMetricsProcessor.java"

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    check-cast v0, Lqsv;

    .line 14
    .line 15
    iget-object v0, v0, Lqsv;->d:Ljava/lang/String;

    .line 16
    .line 17
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    const-string v2, "PerfettoTrigger."

    .line 26
    .line 27
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v10

    .line 31
    const-string v0, "com.google.android.inputmethod.latin."

    .line 32
    .line 33
    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v4

    .line 37
    :try_start_0
    sget-object v0, Lqsq;->a:Lxhg;

    .line 38
    .line 39
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Lxhd;

    .line 44
    .line 45
    const-string v1, "com/google/android/libraries/inputmethod/perfetto/PerfettoTriggerMetricsProcessor"

    .line 46
    .line 47
    const-string v2, "processOpenKeyboardLatency"

    .line 48
    .line 49
    const/16 v3, 0x47

    .line 50
    .line 51
    invoke-interface {v0, v1, v2, v3, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    check-cast v0, Lxhd;

    .line 56
    .line 57
    const-string v1, "Triggering Perfetto trace for %s"

    .line 58
    .line 59
    invoke-interface {v0, v1, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    const-string v0, "/system/bin/trigger_perfetto "

    .line 63
    .line 64
    invoke-static {v4, v0}, La;->cn(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    invoke-static {}, Ljava/lang/Runtime;->getRuntime()Ljava/lang/Runtime;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    invoke-virtual {v1, v0}, Ljava/lang/Runtime;->exec(Ljava/lang/String;)Ljava/lang/Process;

    .line 73
    .line 74
    .line 75
    iget-object v0, p0, Lqsq;->b:Lqhs;

    .line 76
    .line 77
    const/4 v1, 0x1

    .line 78
    invoke-interface {v0, v10, v1}, Lqhs;->b(Ljava/lang/String;Z)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 79
    .line 80
    .line 81
    goto :goto_0

    .line 82
    :catch_0
    move-exception v0

    .line 83
    move-object v9, v0

    .line 84
    sget-object v0, Lqsq;->a:Lxhg;

    .line 85
    .line 86
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 87
    .line 88
    .line 89
    move-result-object v2

    .line 90
    const-string v3, "Failed to trigger Perfetto trace for %s"

    .line 91
    .line 92
    const/16 v7, 0x4b

    .line 93
    .line 94
    const-string v5, "com/google/android/libraries/inputmethod/perfetto/PerfettoTriggerMetricsProcessor"

    .line 95
    .line 96
    const-string v6, "processOpenKeyboardLatency"

    .line 97
    .line 98
    invoke-static/range {v2 .. v9}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 99
    .line 100
    .line 101
    iget-object p0, p0, Lqsq;->b:Lqhs;

    .line 102
    .line 103
    const/4 v0, 0x0

    .line 104
    invoke-interface {p0, v10, v0}, Lqhs;->b(Ljava/lang/String;Z)V

    .line 105
    .line 106
    .line 107
    :cond_0
    :goto_0
    return-void
.end method

.method public final varargs f(Lqic;Lqii;JJ[Ljava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lqsq;->c:Lqia;

    .line 2
    .line 3
    invoke-interface/range {p0 .. p7}, Lqia;->g(Lqic;Lqii;JJ[Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic g(Lqhy;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic h()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final i()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lqsr;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method
