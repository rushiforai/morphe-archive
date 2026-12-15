.class public final Lndz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqph;


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Lndr;

.field public final c:Landroid/app/Dialog;

.field public final d:I


# direct methods
.method public constructor <init>(Ljava/lang/String;ILndr;Landroid/app/Dialog;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lndz;->a:Ljava/lang/String;

    .line 5
    .line 6
    iput p2, p0, Lndz;->d:I

    .line 7
    .line 8
    iput-object p3, p0, Lndz;->b:Lndr;

    .line 9
    .line 10
    iput-object p4, p0, Lndz;->c:Landroid/app/Dialog;

    .line 11
    .line 12
    return-void
.end method

.method static a(Ljava/lang/String;)Z
    .locals 3

    .line 1
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lndx;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    invoke-direct {v1, p0, v2}, Lndx;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    const-class p0, Lndz;

    .line 12
    .line 13
    invoke-virtual {v0, p0, v1}, Lqpm;->j(Ljava/lang/Class;Ljava/util/function/Predicate;)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    return p0
.end method

.method public static c(ILjava/lang/String;Landroid/app/Dialog;)V
    .locals 3

    .line 1
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lndz;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    invoke-direct {v1, p1, p0, v2, p2}, Lndz;-><init>(Ljava/lang/String;ILndr;Landroid/app/Dialog;)V

    .line 9
    .line 10
    .line 11
    const-string p0, "AlertDialogLifecycleNotification.notifyWithDialog->NotificationCenter.notify"

    .line 12
    .line 13
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    :try_start_0
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 17
    .line 18
    .line 19
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 20
    .line 21
    .line 22
    return-void

    .line 23
    :catchall_0
    move-exception p0

    .line 24
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 25
    .line 26
    .line 27
    throw p0
.end method


# virtual methods
.method public final synthetic b()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
