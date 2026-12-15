.class final Lmim;
.super Landroid/content/BroadcastReceiver;
.source "PG"


# instance fields
.field final synthetic a:Lbmr;


# direct methods
.method public constructor <init>(Lmin;Lbmr;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lmim;->a:Lbmr;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Landroid/content/BroadcastReceiver;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final onReceive(Landroid/content/Context;Landroid/content/Intent;)V
    .locals 4

    .line 1
    sget-object p1, Lmin;->a:Lueq;

    .line 2
    .line 3
    const-string p1, "om.google.android.gms.time.TIME_SIGNAL_RESULT"

    .line 4
    .line 5
    sget-object v0, Lmhm;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 6
    .line 7
    invoke-static {p2, p1, v0}, Llqe;->l(Landroid/content/Intent;Ljava/lang/String;Landroid/os/Parcelable$Creator;)Lloi;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    check-cast p1, Lmhm;

    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    const/4 v1, 0x0

    .line 15
    if-nez p1, :cond_0

    .line 16
    .line 17
    sget-object p0, Lmin;->a:Lueq;

    .line 18
    .line 19
    new-array p1, v0, [Ljava/lang/Object;

    .line 20
    .line 21
    aput-object p2, p1, v1

    .line 22
    .line 23
    const-string p2, "Intent received=%s contains unexpectedly null time signal"

    .line 24
    .line 25
    invoke-virtual {p0, p2, p1}, Lueq;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    iget-object p0, p0, Lmim;->a:Lbmr;

    .line 30
    .line 31
    sget-object v2, Lmin;->a:Lueq;

    .line 32
    .line 33
    const/4 v3, 0x2

    .line 34
    new-array v3, v3, [Ljava/lang/Object;

    .line 35
    .line 36
    aput-object p2, v3, v1

    .line 37
    .line 38
    aput-object p1, v3, v0

    .line 39
    .line 40
    const-string p2, "Intent received=%s containing time signal=%s"

    .line 41
    .line 42
    invoke-virtual {v2, p2, v3}, Lueq;->b(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    invoke-interface {p0, p1}, Lbmr;->accept(Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    :goto_0
    return-void
.end method
