.class final Llaj;
.super Landroid/content/BroadcastReceiver;
.source "PG"


# instance fields
.field final synthetic a:Llak;

.field private final b:Llat;

.field private final c:Ljava/lang/Runnable;


# direct methods
.method public constructor <init>(Llak;Llat;Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llaj;->a:Llak;

    .line 5
    .line 6
    invoke-direct {p0}, Landroid/content/BroadcastReceiver;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p2, p0, Llaj;->b:Llat;

    .line 10
    .line 11
    iput-object p3, p0, Llaj;->c:Ljava/lang/Runnable;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final onReceive(Landroid/content/Context;Landroid/content/Intent;)V
    .locals 6

    .line 1
    const-string p1, "android.net.conn.CONNECTIVITY_CHANGE"

    .line 2
    .line 3
    invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    const-string v0, "onReceive"

    .line 12
    .line 13
    const-string v1, "com/google/android/downloader/AndroidConnectivityHandler$NetworkBroadcastReceiver"

    .line 14
    .line 15
    const-string v2, "AndroidConnectivityHandler.java"

    .line 16
    .line 17
    if-nez p1, :cond_0

    .line 18
    .line 19
    sget-object p0, Llak;->a:Lxhg;

    .line 20
    .line 21
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const/16 p1, 0x125

    .line 28
    .line 29
    invoke-interface {p0, v1, v0, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Lxhd;

    .line 34
    .line 35
    invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    const-string p2, "NetworkBroadcastReceiver received an unexpected intent action: %s"

    .line 40
    .line 41
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    const-string p1, "noConnectivity"

    .line 46
    .line 47
    const/4 v3, 0x0

    .line 48
    invoke-virtual {p2, p1, v3}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z

    .line 49
    .line 50
    .line 51
    move-result p1

    .line 52
    if-nez p1, :cond_2

    .line 53
    .line 54
    sget-object p1, Llak;->a:Lxhg;

    .line 55
    .line 56
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    check-cast v3, Lxhd;

    .line 61
    .line 62
    const/16 v4, 0x130

    .line 63
    .line 64
    invoke-interface {v3, v1, v0, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    check-cast v3, Lxhd;

    .line 69
    .line 70
    invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v4

    .line 74
    invoke-virtual {p2}, Landroid/content/Intent;->getExtras()Landroid/os/Bundle;

    .line 75
    .line 76
    .line 77
    move-result-object p2

    .line 78
    const-string v5, "NetworkBroadcastReceiver received intent: %s %s"

    .line 79
    .line 80
    invoke-interface {v3, v5, v4, p2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 81
    .line 82
    .line 83
    iget-object p2, p0, Llaj;->a:Llak;

    .line 84
    .line 85
    iget-object v3, p0, Llaj;->b:Llat;

    .line 86
    .line 87
    invoke-virtual {p2, v3}, Llak;->a(Llat;)Z

    .line 88
    .line 89
    .line 90
    move-result p2

    .line 91
    if-eqz p2, :cond_1

    .line 92
    .line 93
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 94
    .line 95
    .line 96
    move-result-object p1

    .line 97
    check-cast p1, Lxhd;

    .line 98
    .line 99
    const/16 p2, 0x135

    .line 100
    .line 101
    invoke-interface {p1, v1, v0, p2, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 102
    .line 103
    .line 104
    move-result-object p1

    .line 105
    check-cast p1, Lxhd;

    .line 106
    .line 107
    const-string p2, "Connectivity satisfied in BroadcastReceiver, running completion"

    .line 108
    .line 109
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    iget-object p0, p0, Llaj;->c:Ljava/lang/Runnable;

    .line 113
    .line 114
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 115
    .line 116
    .line 117
    goto :goto_0

    .line 118
    :cond_1
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    check-cast p0, Lxhd;

    .line 123
    .line 124
    const/16 p1, 0x138

    .line 125
    .line 126
    invoke-interface {p0, v1, v0, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 127
    .line 128
    .line 129
    move-result-object p0

    .line 130
    check-cast p0, Lxhd;

    .line 131
    .line 132
    const-string p1, "Connectivity NOT satisfied in BroadcastReceiver"

    .line 133
    .line 134
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    goto :goto_0

    .line 138
    :cond_2
    sget-object p0, Llak;->a:Lxhg;

    .line 139
    .line 140
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 141
    .line 142
    .line 143
    move-result-object p0

    .line 144
    check-cast p0, Lxhd;

    .line 145
    .line 146
    const/16 p1, 0x12c

    .line 147
    .line 148
    invoke-interface {p0, v1, v0, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 149
    .line 150
    .line 151
    move-result-object p0

    .line 152
    check-cast p0, Lxhd;

    .line 153
    .line 154
    const-string p1, "NetworkBroadcastReceiver updated but NO_CONNECTIVITY extra set"

    .line 155
    .line 156
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 157
    .line 158
    .line 159
    :goto_0
    return-void
.end method
