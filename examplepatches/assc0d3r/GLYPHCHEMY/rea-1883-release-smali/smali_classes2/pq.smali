.class public Lpq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laqu;


# static fields
.field public static final a:Lpq;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lpq;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lpq;->a:Lpq;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public a(Latk;Lrdr;)V
    .locals 4

    .line 1
    const-string p0, "config"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object p0, Latk;->p:Laqw;

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    invoke-static {p1, p0, v0}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Laqv;

    .line 14
    .line 15
    sget-object v1, Lasc;->b:Lasc;

    .line 16
    .line 17
    const-string v2, "emptyBundle(...)"

    .line 18
    .line 19
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    sget-object v2, Laqv;->a:Laqw;

    .line 23
    .line 24
    new-instance v2, Lrdr;

    .line 25
    .line 26
    invoke-direct {v2, v0}, Lrdr;-><init>([B)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v2}, Lrdr;->g()Laqv;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    iget v0, v0, Laqv;->f:I

    .line 34
    .line 35
    if-eqz p0, :cond_1

    .line 36
    .line 37
    iget-object v0, p0, Laqv;->g:Ljava/util/List;

    .line 38
    .line 39
    invoke-virtual {p2, v0}, Lrdr;->h(Ljava/util/Collection;)V

    .line 40
    .line 41
    .line 42
    iget-object v1, p0, Laqv;->e:Laqz;

    .line 43
    .line 44
    const-string v0, "getImplementationOptions(...)"

    .line 45
    .line 46
    invoke-static {v1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    iget-object v0, p0, Laqv;->h:Latg;

    .line 50
    .line 51
    invoke-virtual {p2, v0}, Lrdr;->i(Latg;)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p0}, Laqv;->d()Ljava/util/List;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    const-string v2, "getSurfaces(...)"

    .line 59
    .line 60
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    :goto_0
    iget v2, p0, Laqv;->f:I

    .line 68
    .line 69
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 70
    .line 71
    .line 72
    move-result v3

    .line 73
    if-eqz v3, :cond_0

    .line 74
    .line 75
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v2

    .line 79
    check-cast v2, Lard;

    .line 80
    .line 81
    invoke-virtual {p2, v2}, Lrdr;->l(Lard;)V

    .line 82
    .line 83
    .line 84
    goto :goto_0

    .line 85
    :cond_0
    move v0, v2

    .line 86
    :cond_1
    invoke-virtual {p2, v1}, Lrdr;->n(Laqz;)V

    .line 87
    .line 88
    .line 89
    new-instance p0, Lsy;

    .line 90
    .line 91
    invoke-direct {p0, p1}, Lsy;-><init>(Laqz;)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {p0, v0}, Lsy;->a(I)I

    .line 95
    .line 96
    .line 97
    move-result v0

    .line 98
    iput v0, p2, Lrdr;->b:I

    .line 99
    .line 100
    invoke-virtual {p0}, Lsy;->b()Lyf;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    invoke-virtual {p2, v0}, Lrdr;->k(Laqz;)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {p0}, Lsy;->h()Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    if-eqz v0, :cond_2

    .line 112
    .line 113
    new-instance v1, Lpp;

    .line 114
    .line 115
    invoke-direct {v1, v0}, Lpp;-><init>(Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;)V

    .line 116
    .line 117
    .line 118
    invoke-virtual {p2, v1}, Lrdr;->q(Laki;)V

    .line 119
    .line 120
    .line 121
    :cond_2
    invoke-virtual {p0}, Lsy;->i()Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    if-eqz p0, :cond_3

    .line 126
    .line 127
    new-instance v0, Lpp;

    .line 128
    .line 129
    invoke-direct {v0, p0}, Lpp;-><init>(Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;)V

    .line 130
    .line 131
    .line 132
    invoke-virtual {p2, v0}, Lrdr;->q(Laki;)V

    .line 133
    .line 134
    .line 135
    :cond_3
    invoke-static {p1}, Lauh;->H(Lask;)Ljava/util/Set;

    .line 136
    .line 137
    .line 138
    move-result-object p0

    .line 139
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 144
    .line 145
    .line 146
    move-result v0

    .line 147
    if-eqz v0, :cond_5

    .line 148
    .line 149
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    check-cast v0, Laqw;

    .line 154
    .line 155
    iget-object v1, v0, Laqw;->a:Ljava/lang/String;

    .line 156
    .line 157
    const-string v2, "camera2.stillCapture.option."

    .line 158
    .line 159
    const/4 v3, 0x0

    .line 160
    invoke-static {v1, v2, v3}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 161
    .line 162
    .line 163
    move-result v1

    .line 164
    if-eqz v1, :cond_4

    .line 165
    .line 166
    invoke-static {p1, v0}, Lauh;->D(Lask;Laqw;)Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v1

    .line 170
    if-eqz v1, :cond_4

    .line 171
    .line 172
    const-string v2, "null cannot be cast to non-null type androidx.camera.core.impl.Config.Option<kotlin.Any>"

    .line 173
    .line 174
    invoke-static {v0, v2}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 175
    .line 176
    .line 177
    invoke-virtual {p2, v0, v1}, Lrdr;->j(Laqw;Ljava/lang/Object;)V

    .line 178
    .line 179
    .line 180
    :cond_4
    goto :goto_1

    .line 181
    :cond_5
    sget-object p0, Lsy;->l:Laqw;

    .line 182
    .line 183
    invoke-static {p1, p0}, Lauh;->I(Lask;Laqw;)Z

    .line 184
    .line 185
    .line 186
    move-result v0

    .line 187
    if-eqz v0, :cond_6

    .line 188
    .line 189
    invoke-static {p1, p0}, Lauh;->D(Lask;Laqw;)Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    move-result-object p1

    .line 193
    invoke-static {p1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 194
    .line 195
    .line 196
    invoke-virtual {p2, p0, p1}, Lrdr;->j(Laqw;Ljava/lang/Object;)V

    .line 197
    .line 198
    .line 199
    :cond_6
    return-void
.end method
