.class final Lfgt;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lrfe;

.field private static final j:Lomh;


# instance fields
.field public final b:Lffr;

.field public c:Landroid/os/Bundle;

.field public d:Z

.field public final e:Lplm;

.field public final f:Lmtp;

.field public final g:Lpmi;

.field public h:Z

.field public i:Z


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "signboard_privatecommand_allowlist"

    .line 2
    .line 3
    const-string v1, "com.google.audio.hearing.visualization.accessibility.scribe"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Lfgt;->j:Lomh;

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    invoke-static {v0, v1}, Lrfe;->e(Lomh;I)Lrfe;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lfgt;->a:Lrfe;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Lffr;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lfgq;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lfgq;-><init>(Lfgt;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lfgt;->e:Lplm;

    .line 10
    .line 11
    new-instance v0, Lfgr;

    .line 12
    .line 13
    invoke-direct {v0, p0}, Lfgr;-><init>(Lfgt;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lfgt;->f:Lmtp;

    .line 17
    .line 18
    new-instance v0, Lfgs;

    .line 19
    .line 20
    invoke-direct {v0, p0}, Lfgs;-><init>(Lfgt;)V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lfgt;->g:Lpmi;

    .line 24
    .line 25
    iput-object p1, p0, Lfgt;->b:Lffr;

    .line 26
    .line 27
    return-void
.end method

.method static bridge synthetic c(Lfgt;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lfgt;->i:Z

    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 6

    .line 1
    iget-object v0, p0, Lfgt;->c:Landroid/os/Bundle;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-object v1, p0, Lfgt;->b:Lffr;

    .line 6
    .line 7
    iget-object v2, v1, Lffr;->H:Lffh;

    .line 8
    .line 9
    invoke-virtual {v2}, Lffh;->c()Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    if-nez v2, :cond_0

    .line 14
    .line 15
    invoke-static {}, Lmtq;->n()V

    .line 16
    .line 17
    .line 18
    :cond_0
    iget-object v2, p0, Lfgt;->f:Lmtp;

    .line 19
    .line 20
    sget-object v3, Lnqi;->a:Lnqi;

    .line 21
    .line 22
    invoke-virtual {v2, v3}, Lmtp;->c(Ljava/util/concurrent/Executor;)V

    .line 23
    .line 24
    .line 25
    const/4 v2, 0x1

    .line 26
    iput-boolean v2, p0, Lfgt;->h:Z

    .line 27
    .line 28
    const-string p0, "PIP_X"

    .line 29
    .line 30
    const/4 v2, -0x1

    .line 31
    invoke-virtual {v0, p0, v2}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    const-string v3, "PIP_Y"

    .line 36
    .line 37
    invoke-virtual {v0, v3, v2}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 38
    .line 39
    .line 40
    move-result v3

    .line 41
    const-string v4, "PIP_W"

    .line 42
    .line 43
    invoke-virtual {v0, v4, v2}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 44
    .line 45
    .line 46
    move-result v4

    .line 47
    const-string v5, "PIP_H"

    .line 48
    .line 49
    invoke-virtual {v0, v5, v2}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    iput p0, v1, Lffr;->y:I

    .line 54
    .line 55
    iput v3, v1, Lffr;->z:I

    .line 56
    .line 57
    iput v4, v1, Lffr;->A:I

    .line 58
    .line 59
    iput v0, v1, Lffr;->B:I

    .line 60
    .line 61
    iget-object p0, v1, Lffr;->f:Lfgp;

    .line 62
    .line 63
    if-eqz p0, :cond_1

    .line 64
    .line 65
    invoke-virtual {p0}, Lfgp;->z()Z

    .line 66
    .line 67
    .line 68
    move-result p0

    .line 69
    if-nez p0, :cond_2

    .line 70
    .line 71
    :cond_1
    invoke-virtual {v1}, Lffr;->C()V

    .line 72
    .line 73
    .line 74
    :cond_2
    return-void
.end method

.method final b(Z)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lfgt;->d:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Landroid/os/Bundle;

    .line 6
    .line 7
    invoke-direct {v0}, Landroid/os/Bundle;-><init>()V

    .line 8
    .line 9
    .line 10
    const-string v1, "SIGNBOARD_STATE"

    .line 11
    .line 12
    invoke-virtual {v0, v1, p1}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Lfgt;->b:Lffr;

    .line 16
    .line 17
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-static {p0}, Lpjh;->G(Loki;)Lpfg;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-interface {p0, v1, v0}, Lpfg;->A(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 26
    .line 27
    .line 28
    :cond_0
    return-void
.end method
