.class public final Lsmd;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Landroid/content/Context;

.field private final c:I

.field private final d:Lsmb;

.field private e:Landroid/media/AudioManager$AudioRecordingCallback;

.field private f:Landroid/os/HandlerThread;

.field private volatile g:Z

.field private volatile h:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/AudioSilenceMonitor"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lsmd;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;ILsmb;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    iput-object p1, p0, Lsmd;->b:Landroid/content/Context;

    .line 12
    .line 13
    iput p2, p0, Lsmd;->c:I

    .line 14
    .line 15
    iput-object p3, p0, Lsmd;->d:Lsmb;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final a(Ljava/util/List;)V
    .locals 5

    .line 1
    if-eqz p1, :cond_3

    .line 2
    .line 3
    iget-boolean v0, p0, Lsmd;->g:Z

    .line 4
    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 8
    .line 9
    .line 10
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_3

    .line 19
    .line 20
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    invoke-static {v0}, Lk$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/media/AudioRecordingConfiguration;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    invoke-static {v0}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/media/AudioRecordingConfiguration;)I

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    iget v2, p0, Lsmd;->c:I

    .line 33
    .line 34
    if-ne v1, v2, :cond_2

    .line 35
    .line 36
    invoke-static {v0}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/media/AudioRecordingConfiguration;)Z

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    invoke-static {v0}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/media/AudioRecordingConfiguration;)I

    .line 41
    .line 42
    .line 43
    if-nez v1, :cond_0

    .line 44
    .line 45
    const/4 v0, 0x1

    .line 46
    iput-boolean v0, p0, Lsmd;->h:Z

    .line 47
    .line 48
    goto :goto_2

    .line 49
    :cond_0
    iget-boolean p1, p0, Lsmd;->h:Z

    .line 50
    .line 51
    if-eqz p1, :cond_1

    .line 52
    .line 53
    sget-object p1, Lsmc;->b:Lsmc;

    .line 54
    .line 55
    goto :goto_1

    .line 56
    :cond_1
    sget-object p1, Lsmc;->a:Lsmc;

    .line 57
    .line 58
    :goto_1
    sget-object v0, Lsmd;->a:Lxhg;

    .line 59
    .line 60
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    check-cast v0, Lxhd;

    .line 65
    .line 66
    const/16 v1, 0x81

    .line 67
    .line 68
    const-string v2, "AudioSilenceMonitor.java"

    .line 69
    .line 70
    const-string v3, "com/google/android/libraries/inputmethod/voice/AudioSilenceMonitor"

    .line 71
    .line 72
    const-string v4, "checkSilenceConfigurations"

    .line 73
    .line 74
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    check-cast v0, Lxhd;

    .line 79
    .line 80
    const-string v1, "Audio capture silenced by system for Gboard (%s). Triggering onSilenceDetected callback."

    .line 81
    .line 82
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {p0}, Lsmd;->c()V

    .line 86
    .line 87
    .line 88
    iget-object p0, p0, Lsmd;->d:Lsmb;

    .line 89
    .line 90
    invoke-interface {p0, p1}, Lsmb;->a(Lsmc;)V

    .line 91
    .line 92
    .line 93
    goto :goto_3

    .line 94
    :cond_2
    :goto_2
    goto :goto_0

    .line 95
    :cond_3
    :goto_3
    return-void
.end method

.method public final b()V
    .locals 7

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1e

    .line 4
    .line 5
    if-lt v0, v1, :cond_1

    .line 6
    .line 7
    iget-boolean v0, p0, Lsmd;->g:Z

    .line 8
    .line 9
    if-nez v0, :cond_1

    .line 10
    .line 11
    sget-object v0, Lsmd;->a:Lxhg;

    .line 12
    .line 13
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    check-cast v1, Lxhd;

    .line 18
    .line 19
    const/16 v2, 0x4e

    .line 20
    .line 21
    const-string v3, "com/google/android/libraries/inputmethod/voice/AudioSilenceMonitor"

    .line 22
    .line 23
    const-string v4, "startMonitoring"

    .line 24
    .line 25
    const-string v5, "AudioSilenceMonitor.java"

    .line 26
    .line 27
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    check-cast v1, Lxhd;

    .line 32
    .line 33
    iget v2, p0, Lsmd;->c:I

    .line 34
    .line 35
    const-string v6, "AudioSilenceMonitor started monitoring for session ID: %d"

    .line 36
    .line 37
    invoke-interface {v1, v6, v2}, Lxhd;->u(Ljava/lang/String;I)V

    .line 38
    .line 39
    .line 40
    iget-object v1, p0, Lsmd;->b:Landroid/content/Context;

    .line 41
    .line 42
    const-string v2, "audio"

    .line 43
    .line 44
    invoke-virtual {v1, v2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    check-cast v1, Landroid/media/AudioManager;

    .line 49
    .line 50
    if-nez v1, :cond_0

    .line 51
    .line 52
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    check-cast p0, Lxhd;

    .line 57
    .line 58
    const/16 v0, 0x52

    .line 59
    .line 60
    invoke-interface {p0, v3, v4, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    check-cast p0, Lxhd;

    .line 65
    .line 66
    const-string v0, "AudioManager is null. Cannot start monitoring silence."

    .line 67
    .line 68
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_0
    new-instance v0, Lsma;

    .line 73
    .line 74
    invoke-direct {v0, p0}, Lsma;-><init>(Lsmd;)V

    .line 75
    .line 76
    .line 77
    iput-object v0, p0, Lsmd;->e:Landroid/media/AudioManager$AudioRecordingCallback;

    .line 78
    .line 79
    const/4 v2, 0x0

    .line 80
    iput-boolean v2, p0, Lsmd;->h:Z

    .line 81
    .line 82
    new-instance v2, Landroid/os/HandlerThread;

    .line 83
    .line 84
    const-string v3, "AudioSilenceMonitorThread"

    .line 85
    .line 86
    invoke-direct {v2, v3}, Landroid/os/HandlerThread;-><init>(Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    iput-object v2, p0, Lsmd;->f:Landroid/os/HandlerThread;

    .line 90
    .line 91
    invoke-virtual {v2}, Landroid/os/HandlerThread;->start()V

    .line 92
    .line 93
    .line 94
    new-instance v2, Landroid/os/Handler;

    .line 95
    .line 96
    iget-object v3, p0, Lsmd;->f:Landroid/os/HandlerThread;

    .line 97
    .line 98
    invoke-virtual {v3}, Landroid/os/HandlerThread;->getLooper()Landroid/os/Looper;

    .line 99
    .line 100
    .line 101
    move-result-object v3

    .line 102
    invoke-direct {v2, v3}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 103
    .line 104
    .line 105
    invoke-static {v1, v0, v2}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/media/AudioManager;Landroid/media/AudioManager$AudioRecordingCallback;Landroid/os/Handler;)V

    .line 106
    .line 107
    .line 108
    const/4 v0, 0x1

    .line 109
    iput-boolean v0, p0, Lsmd;->g:Z

    .line 110
    .line 111
    invoke-static {v1}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/media/AudioManager;)Ljava/util/List;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    if-eqz v0, :cond_1

    .line 116
    .line 117
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 118
    .line 119
    .line 120
    invoke-virtual {p0, v0}, Lsmd;->a(Ljava/util/List;)V

    .line 121
    .line 122
    .line 123
    :cond_1
    :goto_0
    return-void
.end method

.method public final c()V
    .locals 3

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1e

    .line 4
    .line 5
    if-lt v0, v1, :cond_2

    .line 6
    .line 7
    iget-boolean v0, p0, Lsmd;->g:Z

    .line 8
    .line 9
    if-eqz v0, :cond_2

    .line 10
    .line 11
    iget-object v0, p0, Lsmd;->e:Landroid/media/AudioManager$AudioRecordingCallback;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    iget-object v1, p0, Lsmd;->b:Landroid/content/Context;

    .line 16
    .line 17
    const-string v2, "audio"

    .line 18
    .line 19
    invoke-virtual {v1, v2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    check-cast v1, Landroid/media/AudioManager;

    .line 24
    .line 25
    if-eqz v1, :cond_0

    .line 26
    .line 27
    invoke-static {v1, v0}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/media/AudioManager;Landroid/media/AudioManager$AudioRecordingCallback;)V

    .line 28
    .line 29
    .line 30
    :cond_0
    iget-object v0, p0, Lsmd;->f:Landroid/os/HandlerThread;

    .line 31
    .line 32
    const/4 v1, 0x0

    .line 33
    if-eqz v0, :cond_1

    .line 34
    .line 35
    invoke-virtual {v0}, Landroid/os/HandlerThread;->quitSafely()Z

    .line 36
    .line 37
    .line 38
    iput-object v1, p0, Lsmd;->f:Landroid/os/HandlerThread;

    .line 39
    .line 40
    :cond_1
    const/4 v0, 0x0

    .line 41
    iput-boolean v0, p0, Lsmd;->g:Z

    .line 42
    .line 43
    iput-object v1, p0, Lsmd;->e:Landroid/media/AudioManager$AudioRecordingCallback;

    .line 44
    .line 45
    :cond_2
    return-void
.end method
