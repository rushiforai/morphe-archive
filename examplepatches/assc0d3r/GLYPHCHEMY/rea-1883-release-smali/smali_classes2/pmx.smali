.class public final synthetic Lpmx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbmr;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lpmx;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 6

    .line 1
    iget p0, p0, Lpmx;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_9

    .line 4
    .line 5
    check-cast p1, Lasf;

    .line 6
    .line 7
    sget-object p0, Lazd;->a:Lya;

    .line 8
    .line 9
    new-instance p0, Lya;

    .line 10
    .line 11
    new-instance v0, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 17
    .line 18
    const/16 v2, 0x21

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    const/4 v4, 0x0

    .line 22
    if-ge v1, v2, :cond_3

    .line 23
    .line 24
    const-string v1, "SAMSUNG"

    .line 25
    .line 26
    sget-object v5, Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;

    .line 27
    .line 28
    invoke-virtual {v1, v5}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    if-eqz v1, :cond_0

    .line 33
    .line 34
    const-string v1, "F2Q"

    .line 35
    .line 36
    sget-object v5, Landroid/os/Build;->DEVICE:Ljava/lang/String;

    .line 37
    .line 38
    invoke-virtual {v1, v5}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    if-nez v1, :cond_2

    .line 43
    .line 44
    const-string v1, "Q2Q"

    .line 45
    .line 46
    sget-object v5, Landroid/os/Build;->DEVICE:Ljava/lang/String;

    .line 47
    .line 48
    invoke-virtual {v1, v5}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 49
    .line 50
    .line 51
    move-result v1

    .line 52
    if-nez v1, :cond_2

    .line 53
    .line 54
    :cond_0
    const-string v1, "OPPO"

    .line 55
    .line 56
    sget-object v5, Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;

    .line 57
    .line 58
    invoke-virtual {v1, v5}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 59
    .line 60
    .line 61
    move-result v1

    .line 62
    if-eqz v1, :cond_1

    .line 63
    .line 64
    const-string v1, "OP4E75L1"

    .line 65
    .line 66
    sget-object v5, Landroid/os/Build;->DEVICE:Ljava/lang/String;

    .line 67
    .line 68
    invoke-virtual {v1, v5}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 69
    .line 70
    .line 71
    move-result v1

    .line 72
    if-nez v1, :cond_2

    .line 73
    .line 74
    :cond_1
    const-string v1, "LENOVO"

    .line 75
    .line 76
    sget-object v5, Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;

    .line 77
    .line 78
    invoke-virtual {v1, v5}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 79
    .line 80
    .line 81
    move-result v1

    .line 82
    if-eqz v1, :cond_3

    .line 83
    .line 84
    const-string v1, "Q706F"

    .line 85
    .line 86
    sget-object v5, Landroid/os/Build;->DEVICE:Ljava/lang/String;

    .line 87
    .line 88
    invoke-virtual {v1, v5}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 89
    .line 90
    .line 91
    move-result v1

    .line 92
    if-eqz v1, :cond_3

    .line 93
    .line 94
    :cond_2
    move v1, v3

    .line 95
    goto :goto_0

    .line 96
    :cond_3
    move v1, v4

    .line 97
    :goto_0
    const-class v5, Landroidx/camera/view/internal/compat/quirk/SurfaceViewStretchedQuirk;

    .line 98
    .line 99
    invoke-virtual {p1, v5, v1}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 100
    .line 101
    .line 102
    move-result v1

    .line 103
    if-eqz v1, :cond_4

    .line 104
    .line 105
    new-instance v1, Landroidx/camera/view/internal/compat/quirk/SurfaceViewStretchedQuirk;

    .line 106
    .line 107
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 108
    .line 109
    .line 110
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    :cond_4
    const-string v1, "XIAOMI"

    .line 114
    .line 115
    sget-object v5, Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;

    .line 116
    .line 117
    invoke-virtual {v1, v5}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 118
    .line 119
    .line 120
    move-result v1

    .line 121
    if-eqz v1, :cond_5

    .line 122
    .line 123
    const-string v1, "M2101K7AG"

    .line 124
    .line 125
    sget-object v5, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 126
    .line 127
    invoke-virtual {v1, v5}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 128
    .line 129
    .line 130
    move-result v1

    .line 131
    if-eqz v1, :cond_5

    .line 132
    .line 133
    move v1, v3

    .line 134
    goto :goto_1

    .line 135
    :cond_5
    move v1, v4

    .line 136
    :goto_1
    const-class v5, Landroidx/camera/view/internal/compat/quirk/SurfaceViewNotCroppedByParentQuirk;

    .line 137
    .line 138
    invoke-virtual {p1, v5, v1}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 139
    .line 140
    .line 141
    move-result v1

    .line 142
    if-eqz v1, :cond_6

    .line 143
    .line 144
    new-instance v1, Landroidx/camera/view/internal/compat/quirk/SurfaceViewNotCroppedByParentQuirk;

    .line 145
    .line 146
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 147
    .line 148
    .line 149
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 150
    .line 151
    .line 152
    :cond_6
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 153
    .line 154
    if-le v1, v2, :cond_7

    .line 155
    .line 156
    move v3, v4

    .line 157
    :cond_7
    const-class v1, Landroidx/camera/view/internal/compat/quirk/SurfaceViewNotSupportedInExtensionSessionQuirk;

    .line 158
    .line 159
    invoke-virtual {p1, v1, v3}, Lasf;->a(Ljava/lang/Class;Z)Z

    .line 160
    .line 161
    .line 162
    move-result p1

    .line 163
    if-eqz p1, :cond_8

    .line 164
    .line 165
    new-instance p1, Landroidx/camera/view/internal/compat/quirk/SurfaceViewNotSupportedInExtensionSessionQuirk;

    .line 166
    .line 167
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 168
    .line 169
    .line 170
    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 171
    .line 172
    .line 173
    :cond_8
    invoke-direct {p0, v0}, Lya;-><init>(Ljava/util/List;)V

    .line 174
    .line 175
    .line 176
    sput-object p0, Lazd;->a:Lya;

    .line 177
    .line 178
    sget-object p0, Lazd;->a:Lya;

    .line 179
    .line 180
    invoke-static {p0}, Lya;->n(Lya;)V

    .line 181
    .line 182
    .line 183
    const-string p0, "DeviceQuirks"

    .line 184
    .line 185
    const/4 p1, 0x3

    .line 186
    invoke-static {p0, p1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 187
    .line 188
    .line 189
    goto :goto_2

    .line 190
    :cond_9
    check-cast p1, Ljava/lang/Throwable;

    .line 191
    .line 192
    sget-object p0, Lpmy;->f:Lxhg;

    .line 193
    .line 194
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 195
    .line 196
    .line 197
    move-result-object p0

    .line 198
    check-cast p0, Lxhd;

    .line 199
    .line 200
    invoke-interface {p0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 201
    .line 202
    .line 203
    move-result-object p0

    .line 204
    check-cast p0, Lxhd;

    .line 205
    .line 206
    const/16 p1, 0x33

    .line 207
    .line 208
    const-string v0, "IntentSafeguardApplication.java"

    .line 209
    .line 210
    const-string v1, "com/google/android/libraries/inputmethod/intent/IntentSafeguardApplication"

    .line 211
    .line 212
    const-string v2, "exceptionHandler"

    .line 213
    .line 214
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 215
    .line 216
    .line 217
    move-result-object p0

    .line 218
    check-cast p0, Lxhd;

    .line 219
    .line 220
    invoke-interface {p0}, Lxhd;->r()V

    .line 221
    .line 222
    .line 223
    :goto_2
    return-void
.end method
