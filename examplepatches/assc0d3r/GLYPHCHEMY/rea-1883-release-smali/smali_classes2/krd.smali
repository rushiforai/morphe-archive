.class public final Lkrd;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lj$/time/Duration;

.field static c:Z

.field private static l:Lkra;


# instance fields
.field public d:Ljava/lang/Runnable;

.field public e:J

.field public final f:Z

.field public g:Lqib;

.field public h:Z

.field public final i:Landroid/content/Context;

.field public final j:Lsmi;

.field public final k:Lpgl;

.field private m:Z


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/voiceime/VoiceDonationPromoManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkrd;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0xa

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lkrd;->b:Lj$/time/Duration;

    .line 16
    .line 17
    const/4 v0, 0x0

    .line 18
    sput-boolean v0, Lkrd;->c:Z

    .line 19
    .line 20
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lsmi;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lkrd;->m:Z

    .line 6
    .line 7
    iput-boolean v0, p0, Lkrd;->h:Z

    .line 8
    .line 9
    new-instance v0, Lkrc;

    .line 10
    .line 11
    invoke-direct {v0, p0}, Lkrc;-><init>(Lkrd;)V

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Lkrd;->k:Lpgl;

    .line 15
    .line 16
    iput-object p1, p0, Lkrd;->i:Landroid/content/Context;

    .line 17
    .line 18
    iput-object p2, p0, Lkrd;->j:Lsmi;

    .line 19
    .line 20
    invoke-static {p1}, Lkvl;->x(Landroid/content/Context;)Z

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    iput-boolean p1, p0, Lkrd;->f:Z

    .line 25
    .line 26
    return-void
.end method

.method static a(Z)Lxwm;
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    sget-object p0, Lxwm;->b:Lxwm;

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    sget-object p0, Lxwm;->c:Lxwm;

    .line 7
    .line 8
    :goto_0
    return-object p0
.end method

.method public static d()V
    .locals 3

    .line 1
    sget-object v0, Lkrd;->l:Lkra;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-object v1, v0, Lkra;->d:Lndy;

    .line 6
    .line 7
    invoke-virtual {v1}, Lndy;->h()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Lkra;->e:Lndy;

    .line 11
    .line 12
    invoke-virtual {v1}, Lndy;->h()V

    .line 13
    .line 14
    .line 15
    iget-object v1, v0, Lkra;->g:Landroid/app/Dialog;

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    if-eqz v1, :cond_1

    .line 19
    .line 20
    invoke-virtual {v1}, Landroid/app/Dialog;->isShowing()Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-eqz v1, :cond_0

    .line 25
    .line 26
    iget-object v1, v0, Lkra;->g:Landroid/app/Dialog;

    .line 27
    .line 28
    invoke-virtual {v1}, Landroid/app/Dialog;->dismiss()V

    .line 29
    .line 30
    .line 31
    :cond_0
    iput-object v2, v0, Lkra;->g:Landroid/app/Dialog;

    .line 32
    .line 33
    :cond_1
    sput-object v2, Lkrd;->l:Lkra;

    .line 34
    .line 35
    :cond_2
    return-void
.end method

.method public static f(Landroid/content/Context;)V
    .locals 5

    .line 1
    invoke-static {p0}, Lkvl;->x(Landroid/content/Context;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const-wide v0, 0x39ef8b000L

    .line 8
    .line 9
    .line 10
    .line 11
    .line 12
    invoke-static {p0, v0, v1}, Lkvl;->u(Landroid/content/Context;J)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    sget-object v0, Lkrd;->a:Lxhg;

    .line 19
    .line 20
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Lxhd;

    .line 25
    .line 26
    const/16 v1, 0x9d

    .line 27
    .line 28
    const-string v2, "VoiceDonationPromoManager.java"

    .line 29
    .line 30
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/VoiceDonationPromoManager"

    .line 31
    .line 32
    const-string v4, "maybeDisableVoiceDonation"

    .line 33
    .line 34
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    check-cast v0, Lxhd;

    .line 39
    .line 40
    const-string v1, "reset voice donation preferences due to expired consent"

    .line 41
    .line 42
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    invoke-static {p0}, Lkrd;->i(Landroid/content/Context;)V

    .line 46
    .line 47
    .line 48
    :cond_0
    return-void
.end method

.method public static g(Landroid/content/Context;)V
    .locals 3

    .line 1
    new-instance v0, Lrfu;

    .line 2
    .line 3
    const/16 v1, 0xf

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lrfu;-><init>(I)V

    .line 6
    .line 7
    .line 8
    const v1, 0x7f140a72

    .line 9
    .line 10
    .line 11
    const v2, 0x7f140978

    .line 12
    .line 13
    .line 14
    filled-new-array {v1, v2}, [I

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    invoke-virtual {v0, p0, v1}, Lrfu;->a(Landroid/content/Context;[I)V

    .line 19
    .line 20
    .line 21
    invoke-static {p0, v0}, Lppj;->f(Landroid/content/Context;Lrfu;)Z

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public static i(Landroid/content/Context;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-static {p0, v0}, Lkvl;->t(Landroid/content/Context;Z)V

    .line 3
    .line 4
    .line 5
    invoke-static {p0, v0}, Lkvl;->q(Landroid/content/Context;Z)V

    .line 6
    .line 7
    .line 8
    invoke-static {p0, v0}, Lkvl;->p(Landroid/content/Context;Z)V

    .line 9
    .line 10
    .line 11
    invoke-static {p0, v0}, Lkvl;->r(Landroid/content/Context;I)V

    .line 12
    .line 13
    .line 14
    invoke-static {p0, v0}, Lkvl;->s(Landroid/content/Context;Z)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public static k(Landroid/content/Context;Lsmi;Z)V
    .locals 4

    .line 1
    invoke-static {}, Lkrd;->d()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lkra;

    .line 5
    .line 6
    invoke-direct {v0, p0, p1, p2}, Lkra;-><init>(Landroid/content/Context;Lsmi;Z)V

    .line 7
    .line 8
    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    invoke-interface {p1}, Lsmi;->e()Lqhw;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    sget-object v1, Lsmt;->y:Lsmt;

    .line 16
    .line 17
    invoke-static {p2}, Lkrd;->a(Z)Lxwm;

    .line 18
    .line 19
    .line 20
    move-result-object p2

    .line 21
    const/4 v2, 0x3

    .line 22
    new-array v2, v2, [Ljava/lang/Object;

    .line 23
    .line 24
    const/4 v3, 0x0

    .line 25
    aput-object p2, v2, v3

    .line 26
    .line 27
    const/4 p2, 0x4

    .line 28
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 29
    .line 30
    .line 31
    move-result-object p2

    .line 32
    const/4 v3, 0x1

    .line 33
    aput-object p2, v2, v3

    .line 34
    .line 35
    invoke-static {p0}, Lkvl;->o(Landroid/content/Context;)I

    .line 36
    .line 37
    .line 38
    move-result p0

    .line 39
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    const/4 p2, 0x2

    .line 44
    aput-object p0, v2, p2

    .line 45
    .line 46
    invoke-interface {p1, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    :cond_0
    sput-object v0, Lkrd;->l:Lkra;

    .line 50
    .line 51
    iget-object p0, v0, Lkra;->b:Landroid/content/Context;

    .line 52
    .line 53
    sget-object p1, Lnds;->a:Lndt;

    .line 54
    .line 55
    const-string p2, "IntroDialog"

    .line 56
    .line 57
    invoke-virtual {v0, p2}, Lkra;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object p2

    .line 61
    invoke-interface {p1, p0, p2}, Lndt;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    return-void
.end method


# virtual methods
.method public final b()V
    .locals 5

    .line 1
    sget-object v0, Lkrd;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0xab

    .line 10
    .line 11
    const-string v2, "VoiceDonationPromoManager.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/VoiceDonationPromoManager"

    .line 14
    .line 15
    const-string v4, "clearBanner"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "clear voice donation banner"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {p0}, Lkrd;->c()V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0}, Lkrd;->e()V

    .line 32
    .line 33
    .line 34
    return-void
.end method

.method public final c()V
    .locals 1

    .line 1
    iget-object v0, p0, Lkrd;->k:Lpgl;

    .line 2
    .line 3
    invoke-virtual {v0}, Lpgl;->j()V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-boolean v0, p0, Lkrd;->m:Z

    .line 8
    .line 9
    sput-boolean v0, Lkrd;->c:Z

    .line 10
    .line 11
    iget-object v0, p0, Lkrd;->d:Ljava/lang/Runnable;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-static {v0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    const/4 v0, 0x0

    .line 19
    iput-object v0, p0, Lkrd;->d:Ljava/lang/Runnable;

    .line 20
    .line 21
    return-void
.end method

.method public final e()V
    .locals 2

    .line 1
    iget-boolean p0, p0, Lkrd;->f:Z

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eq v0, p0, :cond_0

    .line 5
    .line 6
    const-string p0, "voice_donation_promo_banner"

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const-string p0, "voice_donation_renewal_banner"

    .line 10
    .line 11
    :goto_0
    const/4 v1, 0x0

    .line 12
    invoke-static {p0, v1, v0}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final h()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lkrd;->m:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 10
    .line 11
    .line 12
    move-result-wide v0

    .line 13
    iput-wide v0, p0, Lkrd;->e:J

    .line 14
    .line 15
    iget-object p0, p0, Lkrd;->k:Lpgl;

    .line 16
    .line 17
    sget-object v0, Lnqi;->b:Lnqi;

    .line 18
    .line 19
    invoke-virtual {p0, v0}, Lpgl;->i(Ljava/util/concurrent/Executor;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method public final j()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lkrd;->m:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Lkrd;->m:Z

    .line 7
    .line 8
    :cond_0
    return-void
.end method
