.class public final synthetic Ltkz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/media/AudioManager$OnCommunicationDeviceChangedListener;


# instance fields
.field public final synthetic a:Ltla;

.field public final synthetic b:Landroid/media/AudioDeviceInfo;

.field public final synthetic c:Ljava/util/function/Consumer;

.field public final synthetic d:Lswj;


# direct methods
.method public synthetic constructor <init>(Ltla;Landroid/media/AudioDeviceInfo;Lswj;Ljava/util/function/Consumer;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltkz;->a:Ltla;

    .line 5
    .line 6
    iput-object p2, p0, Ltkz;->b:Landroid/media/AudioDeviceInfo;

    .line 7
    .line 8
    iput-object p3, p0, Ltkz;->d:Lswj;

    .line 9
    .line 10
    iput-object p4, p0, Ltkz;->c:Ljava/util/function/Consumer;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final onCommunicationDeviceChanged(Landroid/media/AudioDeviceInfo;)V
    .locals 7

    .line 1
    iget-object v0, p0, Ltkz;->a:Ltla;

    .line 2
    .line 3
    iget-object v1, p0, Ltkz;->d:Lswj;

    .line 4
    .line 5
    iget-object v2, p0, Ltkz;->c:Ljava/util/function/Consumer;

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Ltkz;->b:Landroid/media/AudioDeviceInfo;

    .line 10
    .line 11
    invoke-virtual {p1}, Landroid/media/AudioDeviceInfo;->getId()I

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    invoke-virtual {p0}, Landroid/media/AudioDeviceInfo;->getId()I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-ne v3, p0, :cond_0

    .line 20
    .line 21
    sget-object p0, Ltla;->a:Lxhg;

    .line 22
    .line 23
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    const/16 v3, 0xa1

    .line 30
    .line 31
    const-string v4, "AudioFocusHandler.java"

    .line 32
    .line 33
    const-string v5, "com/google/android/libraries/inputmethod/voice/utils/AudioFocusHandler"

    .line 34
    .line 35
    const-string v6, "setDeviceWithTimeout"

    .line 36
    .line 37
    invoke-interface {p0, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    check-cast p0, Lxhd;

    .line 42
    .line 43
    invoke-virtual {p1}, Landroid/media/AudioDeviceInfo;->getProductName()Ljava/lang/CharSequence;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    invoke-virtual {p1}, Landroid/media/AudioDeviceInfo;->getType()I

    .line 48
    .line 49
    .line 50
    move-result v4

    .line 51
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 52
    .line 53
    .line 54
    move-result-object v4

    .line 55
    invoke-virtual {p1}, Landroid/media/AudioDeviceInfo;->getId()I

    .line 56
    .line 57
    .line 58
    move-result p1

    .line 59
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    const-string v5, "Communication device successfully changed to: %s (type=%d, id=%d)"

    .line 64
    .line 65
    invoke-interface {p0, v5, v3, v4, p1}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    iget-object p0, v0, Ltla;->b:Landroid/os/Handler;

    .line 69
    .line 70
    invoke-virtual {p0, v1}, Landroid/os/Handler;->removeCallbacksAndMessages(Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    sget-object p0, Ltlz;->b:Ltlz;

    .line 74
    .line 75
    invoke-static {v2, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_0
    iget-object p0, v0, Ltla;->b:Landroid/os/Handler;

    .line 80
    .line 81
    invoke-virtual {p0, v1}, Landroid/os/Handler;->removeCallbacksAndMessages(Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    sget-object p0, Ltlz;->d:Ltlz;

    .line 85
    .line 86
    invoke-static {v2, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 87
    .line 88
    .line 89
    :goto_0
    return-void
.end method
