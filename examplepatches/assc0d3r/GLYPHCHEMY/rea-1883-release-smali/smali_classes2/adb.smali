.class public final Ladb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Landroid/hardware/camera2/CameraManager;

.field public final c:Ladjb;

.field public final d:Ladil;

.field public final e:Ladio;

.field public final f:Ladhd;

.field public final g:Ladjd;

.field public final h:Lzpm;

.field private final i:Ladci;

.field private final j:Ladbd;

.field private final k:Ladds;


# direct methods
.method public constructor <init>(Lactd;Lzpm;Ljava/lang/String;Ladds;)V
    .locals 1

    .line 1
    const-string v0, "threads"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "cameraId"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "cameraPipeJob"

    .line 12
    .line 13
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object p2, p0, Ladb;->h:Lzpm;

    .line 20
    .line 21
    iput-object p3, p0, Ladb;->a:Ljava/lang/String;

    .line 22
    .line 23
    invoke-interface {p1}, Lactd;->get()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    check-cast p1, Landroid/hardware/camera2/CameraManager;

    .line 28
    .line 29
    iput-object p1, p0, Ladb;->b:Landroid/hardware/camera2/CameraManager;

    .line 30
    .line 31
    new-instance p1, Ladfb;

    .line 32
    .line 33
    invoke-direct {p1, p4}, Laddu;-><init>(Ladds;)V

    .line 34
    .line 35
    .line 36
    iget-object p2, p2, Lzpm;->f:Ljava/lang/Object;

    .line 37
    .line 38
    new-instance p3, Ladch;

    .line 39
    .line 40
    const-string p4, "CXCP-CameraStatusMonitor"

    .line 41
    .line 42
    invoke-direct {p3, p4}, Ladch;-><init>(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    check-cast p2, Lacvs;

    .line 46
    .line 47
    invoke-virtual {p2, p3}, Lacvs;->plus(Lacwc;)Lacwc;

    .line 48
    .line 49
    .line 50
    move-result-object p2

    .line 51
    invoke-static {p1, p2}, Lzws;->G(Lacwa;Lacwc;)Lacwc;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    invoke-static {p1}, Ladcl;->g(Lacwc;)Ladci;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    iput-object p1, p0, Ladb;->i:Ladci;

    .line 60
    .line 61
    sget-object p2, Ladbh;->a:Ladbh;

    .line 62
    .line 63
    new-instance p3, Ladbd;

    .line 64
    .line 65
    const/4 p4, 0x0

    .line 66
    invoke-direct {p3, p4, p2}, Ladbd;-><init>(ZLacyz;)V

    .line 67
    .line 68
    .line 69
    iput-object p3, p0, Ladb;->j:Ladbd;

    .line 70
    .line 71
    sget-object p2, Laip;->a:Laip;

    .line 72
    .line 73
    invoke-static {p2}, Ladje;->a(Ljava/lang/Object;)Ladjd;

    .line 74
    .line 75
    .line 76
    move-result-object p2

    .line 77
    iput-object p2, p0, Ladb;->g:Ladjd;

    .line 78
    .line 79
    new-instance p3, Ladin;

    .line 80
    .line 81
    const/4 v0, 0x0

    .line 82
    invoke-direct {p3, p2, v0}, Ladin;-><init>(Ladjb;Ladds;)V

    .line 83
    .line 84
    .line 85
    iput-object p3, p0, Ladb;->c:Ladjb;

    .line 86
    .line 87
    const/4 p2, 0x1

    .line 88
    invoke-static {p4, p4, p2}, Ladis;->d(III)Ladil;

    .line 89
    .line 90
    .line 91
    move-result-object p2

    .line 92
    iput-object p2, p0, Ladb;->d:Ladil;

    .line 93
    .line 94
    new-instance p3, Ladim;

    .line 95
    .line 96
    invoke-direct {p3, p2, v0}, Ladim;-><init>(Ladio;Ladds;)V

    .line 97
    .line 98
    .line 99
    iput-object p3, p0, Ladb;->e:Ladio;

    .line 100
    .line 101
    new-instance p2, Laco;

    .line 102
    .line 103
    const/4 p3, 0x2

    .line 104
    invoke-direct {p2, p0, v0, p3}, Laco;-><init>(Ladb;Lacvx;I)V

    .line 105
    .line 106
    .line 107
    new-instance p3, Ladgx;

    .line 108
    .line 109
    invoke-direct {p3, p2}, Ladgx;-><init>(Lacxw;)V

    .line 110
    .line 111
    .line 112
    iput-object p3, p0, Ladb;->f:Ladhd;

    .line 113
    .line 114
    new-instance p2, Lpi;

    .line 115
    .line 116
    const/16 p3, 0xd

    .line 117
    .line 118
    invoke-direct {p2, p0, v0, p3}, Lpi;-><init>(Ladb;Lacvx;I)V

    .line 119
    .line 120
    .line 121
    const/4 p3, 0x3

    .line 122
    invoke-static {p1, v0, p4, p2, p3}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 123
    .line 124
    .line 125
    move-result-object p1

    .line 126
    iput-object p1, p0, Ladb;->k:Ladds;

    .line 127
    .line 128
    return-void
.end method


# virtual methods
.method public final close()V
    .locals 2

    .line 1
    iget-object v0, p0, Ladb;->j:Ladbd;

    .line 2
    .line 3
    invoke-virtual {v0}, Ladbd;->b()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Ladb;->k:Ladds;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-interface {v0, v1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Ladb;->i:Ladci;

    .line 16
    .line 17
    invoke-static {p0, v1}, Ladcl;->i(Ladci;Ljava/util/concurrent/CancellationException;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method
