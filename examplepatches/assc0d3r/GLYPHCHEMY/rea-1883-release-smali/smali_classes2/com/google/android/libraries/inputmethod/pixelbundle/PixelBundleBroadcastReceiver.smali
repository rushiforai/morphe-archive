.class public final Lcom/google/android/libraries/inputmethod/pixelbundle/PixelBundleBroadcastReceiver;
.super Landroid/content/BroadcastReceiver;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/pixelbundle/PixelBundleBroadcastReceiver"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/libraries/inputmethod/pixelbundle/PixelBundleBroadcastReceiver;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Landroid/content/BroadcastReceiver;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final onReceive(Landroid/content/Context;Landroid/content/Intent;)V
    .locals 8

    .line 1
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v0, 0x24

    .line 4
    .line 5
    const-string v1, "onReceive"

    .line 6
    .line 7
    const-string v2, "com/google/android/libraries/inputmethod/pixelbundle/PixelBundleBroadcastReceiver"

    .line 8
    .line 9
    const-string v3, "PixelBundleBroadcastReceiver.java"

    .line 10
    .line 11
    if-lt p0, v0, :cond_3

    .line 12
    .line 13
    sget-object p0, Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;

    .line 14
    .line 15
    const-string v0, "Google"

    .line 16
    .line 17
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-eqz p0, :cond_3

    .line 22
    .line 23
    invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    if-eqz p0, :cond_3

    .line 28
    .line 29
    invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    if-eqz p0, :cond_2

    .line 34
    .line 35
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 36
    .line 37
    .line 38
    move-result p2

    .line 39
    const v0, -0x7306c3ff

    .line 40
    .line 41
    .line 42
    const-string v4, ""

    .line 43
    .line 44
    const/4 v5, 0x0

    .line 45
    const v6, 0x7f1409ff

    .line 46
    .line 47
    .line 48
    const v7, 0x7f140acf

    .line 49
    .line 50
    .line 51
    if-eq p2, v0, :cond_0

    .line 52
    .line 53
    const v0, 0x6227ce1

    .line 54
    .line 55
    .line 56
    if-ne p2, v0, :cond_2

    .line 57
    .line 58
    const-string p2, "com.google.android.apps.pixel.bundle.action.THEME_ADDED"

    .line 59
    .line 60
    invoke-virtual {p0, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    move-result p2

    .line 64
    if-eqz p2, :cond_2

    .line 65
    .line 66
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    invoke-static {p1, v5}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    invoke-static {p0}, Lrfl;->u(Lqzm;)Z

    .line 75
    .line 76
    .line 77
    move-result p2

    .line 78
    if-nez p2, :cond_4

    .line 79
    .line 80
    invoke-virtual {p0, v6, v4}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object p2

    .line 84
    invoke-virtual {p1, v7, p2}, Lqzm;->T(ILjava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {p0, v6}, Lcgm;->v(I)V

    .line 88
    .line 89
    .line 90
    invoke-static {}, Lply;->a()V

    .line 91
    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_0
    const-string p2, "com.google.android.apps.pixel.bundle.action.THEME_REMOVED"

    .line 95
    .line 96
    invoke-virtual {p0, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 97
    .line 98
    .line 99
    move-result p2

    .line 100
    if-eqz p2, :cond_2

    .line 101
    .line 102
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    invoke-static {p1, v5}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    invoke-virtual {p1, v7, v4}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object p2

    .line 114
    invoke-static {p0}, Lrfl;->u(Lqzm;)Z

    .line 115
    .line 116
    .line 117
    move-result v0

    .line 118
    if-eqz v0, :cond_1

    .line 119
    .line 120
    invoke-virtual {p2}, Ljava/lang/String;->isEmpty()Z

    .line 121
    .line 122
    .line 123
    move-result v0

    .line 124
    if-nez v0, :cond_1

    .line 125
    .line 126
    invoke-virtual {p0, v6, p2}, Lqzm;->T(ILjava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {p1, v7}, Lcgm;->v(I)V

    .line 130
    .line 131
    .line 132
    invoke-static {}, Lply;->a()V

    .line 133
    .line 134
    .line 135
    goto :goto_0

    .line 136
    :cond_1
    invoke-virtual {p1, v7}, Lcgm;->v(I)V

    .line 137
    .line 138
    .line 139
    goto :goto_0

    .line 140
    :cond_2
    sget-object p1, Lcom/google/android/libraries/inputmethod/pixelbundle/PixelBundleBroadcastReceiver;->a:Lxhg;

    .line 141
    .line 142
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 143
    .line 144
    .line 145
    move-result-object p1

    .line 146
    check-cast p1, Lxhd;

    .line 147
    .line 148
    const/16 p2, 0x1e

    .line 149
    .line 150
    invoke-interface {p1, v2, v1, p2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 151
    .line 152
    .line 153
    move-result-object p1

    .line 154
    check-cast p1, Lxhd;

    .line 155
    .line 156
    const-string p2, "Unknown action: %s"

    .line 157
    .line 158
    invoke-interface {p1, p2, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 159
    .line 160
    .line 161
    goto :goto_0

    .line 162
    :cond_3
    sget-object p0, Lcom/google/android/libraries/inputmethod/pixelbundle/PixelBundleBroadcastReceiver;->a:Lxhg;

    .line 163
    .line 164
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    check-cast p0, Lxhd;

    .line 169
    .line 170
    const/16 p1, 0x16

    .line 171
    .line 172
    invoke-interface {p0, v2, v1, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 173
    .line 174
    .line 175
    move-result-object p0

    .line 176
    check-cast p0, Lxhd;

    .line 177
    .line 178
    invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    .line 179
    .line 180
    .line 181
    move-result-object p1

    .line 182
    const-string p2, "Rejected the broadcast. action:%s"

    .line 183
    .line 184
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 185
    .line 186
    .line 187
    :cond_4
    :goto_0
    return-void
.end method
