.class public final Lnbj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqpl;


# instance fields
.field final synthetic a:Landroidx/preference/Preference;


# direct methods
.method public constructor <init>(Lfcf;Landroidx/preference/Preference;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lnbj;->a:Landroidx/preference/Preference;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final c(Lnbl;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lnbj;->a:Landroidx/preference/Preference;

    .line 2
    .line 3
    invoke-static {p0, p1}, Lfcf;->d(Landroidx/preference/Preference;Lnbl;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final ei(Ljava/lang/Class;)V
    .locals 0

    .line 1
    const-string p1, "AccountStateNotification$Listener.onClear"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    sget-object p1, Lnbl;->a:Lnbl;

    .line 7
    .line 8
    invoke-virtual {p0, p1}, Lnbj;->c(Lnbl;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    .line 11
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :catchall_0
    move-exception p0

    .line 16
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 17
    .line 18
    .line 19
    throw p0
.end method

.method public final synthetic ej(Lqph;)V
    .locals 1

    .line 1
    const-string v0, "AccountStateNotification$Listener.onReceive"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    check-cast p1, Lnbl;

    .line 7
    .line 8
    invoke-virtual {p0, p1}, Lnbj;->c(Lnbl;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    .line 11
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :catchall_0
    move-exception p0

    .line 16
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 17
    .line 18
    .line 19
    throw p0
.end method
