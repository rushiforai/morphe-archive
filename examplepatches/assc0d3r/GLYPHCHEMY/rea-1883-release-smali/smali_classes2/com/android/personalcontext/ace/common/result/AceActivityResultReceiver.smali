.class public final Lcom/android/personalcontext/ace/common/result/AceActivityResultReceiver;
.super Landroid/os/ResultReceiver;
.source "PG"


# instance fields
.field private final a:Lacxs;


# direct methods
.method public constructor <init>(Landroid/os/Handler;Lacxs;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Landroid/os/ResultReceiver;-><init>(Landroid/os/Handler;)V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Lcom/android/personalcontext/ace/common/result/AceActivityResultReceiver;->a:Lacxs;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method protected final onReceiveResult(ILandroid/os/Bundle;)V
    .locals 2

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    const-string v0, "com.android.personalcontext.ace.extra.ACTIVITY_RESULT_DATA"

    .line 4
    .line 5
    const-class v1, Landroid/content/Intent;

    .line 6
    .line 7
    invoke-static {p2, v0, v1}, Lbon;->t(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p2

    .line 11
    check-cast p2, Landroid/content/Intent;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p2, 0x0

    .line 15
    :goto_0
    iget-object p0, p0, Lcom/android/personalcontext/ace/common/result/AceActivityResultReceiver;->a:Lacxs;

    .line 16
    .line 17
    new-instance v0, Lnk;

    .line 18
    .line 19
    invoke-direct {v0, p1, p2}, Lnk;-><init>(ILandroid/content/Intent;)V

    .line 20
    .line 21
    .line 22
    invoke-interface {p0, v0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    return-void
.end method
