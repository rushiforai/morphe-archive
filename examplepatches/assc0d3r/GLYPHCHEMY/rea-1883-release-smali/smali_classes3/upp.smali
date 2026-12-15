.class public final Lupp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/os/Handler$Callback;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Leei;I)V
    .locals 0

    .line 1
    iput p2, p0, Lupp;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lupp;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lupq;I)V
    .locals 0

    .line 12
    iput p2, p0, Lupp;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lupp;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final handleMessage(Landroid/os/Message;)Z
    .locals 5

    .line 1
    iget v0, p0, Lupp;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    iget v0, p1, Landroid/os/Message;->what:I

    .line 8
    .line 9
    if-ne v0, v2, :cond_0

    .line 10
    .line 11
    iget-object p1, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p1, Leeh;

    .line 14
    .line 15
    iget-object p0, p0, Lupp;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p0, Leei;

    .line 18
    .line 19
    invoke-virtual {p0, p1}, Leei;->c(Leeh;)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    iget v0, p1, Landroid/os/Message;->what:I

    .line 24
    .line 25
    const/4 v2, 0x2

    .line 26
    if-ne v0, v2, :cond_3

    .line 27
    .line 28
    iget-object p1, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast p1, Leeh;

    .line 31
    .line 32
    iget-object p0, p0, Lupp;->a:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast p0, Leei;

    .line 35
    .line 36
    iget-object p0, p0, Leei;->c:Lduw;

    .line 37
    .line 38
    invoke-virtual {p0, p1}, Lduw;->l(Legn;)V

    .line 39
    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_1
    iget v0, p1, Landroid/os/Message;->what:I

    .line 43
    .line 44
    if-eq v0, v2, :cond_2

    .line 45
    .line 46
    sget-object p0, Lujt;->a:Lxin;

    .line 47
    .line 48
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    check-cast p0, Lxij;

    .line 53
    .line 54
    const/16 v0, 0x14e

    .line 55
    .line 56
    const-string v2, "AbstractForegroundTaskService.java"

    .line 57
    .line 58
    const-string v3, "com/google/android/libraries/micore/superpacks/scheduling/AbstractForegroundTaskService$HandlerCallback"

    .line 59
    .line 60
    const-string v4, "handleMessage"

    .line 61
    .line 62
    invoke-interface {p0, v3, v4, v0, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    check-cast p0, Lxij;

    .line 67
    .line 68
    const-string v0, "Unknown message: %s"

    .line 69
    .line 70
    invoke-interface {p0, v0, p1}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    goto :goto_1

    .line 74
    :cond_2
    iget-object p0, p0, Lupp;->a:Ljava/lang/Object;

    .line 75
    .line 76
    check-cast p0, Lupq;

    .line 77
    .line 78
    invoke-virtual {p0}, Lupq;->j()V

    .line 79
    .line 80
    .line 81
    :goto_0
    move v1, v2

    .line 82
    :cond_3
    :goto_1
    return v1
.end method
