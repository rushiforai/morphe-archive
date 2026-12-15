.class public final Lpt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lato;


# instance fields
.field private final b:Z

.field private final c:Lva;


# direct methods
.method public constructor <init>(Landroid/content/Context;Z)V
    .locals 1

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-boolean p2, p0, Lpt;->b:Z

    .line 10
    .line 11
    sget-object p2, Lva;->e:La;

    .line 12
    .line 13
    invoke-virtual {p2, p1}, La;->bG(Landroid/content/Context;)Lva;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    iput-object p2, p0, Lpt;->c:Lva;

    .line 18
    .line 19
    instance-of p0, p1, Landroid/app/Application;

    .line 20
    .line 21
    const-string p2, "CXCP"

    .line 22
    .line 23
    if-eqz p0, :cond_0

    .line 24
    .line 25
    const/4 p0, 0x4

    .line 26
    invoke-static {p2, p0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    if-eqz p0, :cond_0

    .line 31
    .line 32
    const-string p0, "The provided context ("

    .line 33
    .line 34
    const-string v0, ") is application scoped and will be used to infer the default display for computing the default preview size, orientation, and default aspect ratio for UseCase outputs."

    .line 35
    .line 36
    invoke-static {p1, p0, v0}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    invoke-static {p2, p0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 41
    .line 42
    .line 43
    :cond_0
    const/4 p0, 0x3

    .line 44
    invoke-static {p2, p0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 45
    .line 46
    .line 47
    return-void
.end method


# virtual methods
.method public final a(Latm;I)Laqz;
    .locals 8

    .line 1
    const-string v0, "captureType"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "CXCP"

    .line 7
    .line 8
    const/4 v1, 0x3

    .line 9
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    :cond_0
    invoke-static {}, Larz;->a()Larz;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    new-instance v2, Lasn;

    .line 23
    .line 24
    invoke-direct {v2}, Lasn;-><init>()V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p1}, Latm;->ordinal()I

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    const/4 v4, 0x4

    .line 32
    const/4 v5, 0x5

    .line 33
    const/4 v6, 0x2

    .line 34
    const/4 v7, 0x1

    .line 35
    if-eqz v3, :cond_3

    .line 36
    .line 37
    if-eq v3, v7, :cond_3

    .line 38
    .line 39
    if-eq v3, v6, :cond_3

    .line 40
    .line 41
    if-eq v3, v1, :cond_1

    .line 42
    .line 43
    if-eq v3, v4, :cond_3

    .line 44
    .line 45
    if-eq v3, v5, :cond_3

    .line 46
    .line 47
    new-instance p0, Lacti;

    .line 48
    .line 49
    invoke-direct {p0}, Lacti;-><init>()V

    .line 50
    .line 51
    .line 52
    throw p0

    .line 53
    :cond_1
    sget-object v3, Lro;->a:Lya;

    .line 54
    .line 55
    const-class v3, Landroidx/camera/camera2/compat/quirk/PreviewUnderExposureQuirk;

    .line 56
    .line 57
    invoke-static {v3}, Lro;->a(Ljava/lang/Class;)Lase;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    if-eqz v3, :cond_2

    .line 62
    .line 63
    move v3, v7

    .line 64
    goto :goto_0

    .line 65
    :cond_2
    move v3, v1

    .line 66
    :goto_0
    invoke-virtual {v2, v3}, Lasn;->m(I)V

    .line 67
    .line 68
    .line 69
    goto :goto_1

    .line 70
    :cond_3
    invoke-virtual {v2, v7}, Lasn;->m(I)V

    .line 71
    .line 72
    .line 73
    :goto_1
    sget-object v3, Latk;->o:Laqw;

    .line 74
    .line 75
    invoke-virtual {v2}, Lasn;->a()Lasu;

    .line 76
    .line 77
    .line 78
    move-result-object v2

    .line 79
    invoke-virtual {v0, v3, v2}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    new-instance v2, Lrdr;

    .line 83
    .line 84
    const/4 v3, 0x0

    .line 85
    invoke-direct {v2, v3}, Lrdr;-><init>([B)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {p1}, Latm;->ordinal()I

    .line 89
    .line 90
    .line 91
    move-result v3

    .line 92
    if-eqz v3, :cond_7

    .line 93
    .line 94
    if-eq v3, v7, :cond_6

    .line 95
    .line 96
    if-eq v3, v6, :cond_6

    .line 97
    .line 98
    if-eq v3, v1, :cond_4

    .line 99
    .line 100
    if-eq v3, v4, :cond_6

    .line 101
    .line 102
    if-eq v3, v5, :cond_6

    .line 103
    .line 104
    new-instance p0, Lacti;

    .line 105
    .line 106
    invoke-direct {p0}, Lacti;-><init>()V

    .line 107
    .line 108
    .line 109
    throw p0

    .line 110
    :cond_4
    sget-object p2, Lro;->a:Lya;

    .line 111
    .line 112
    const-class p2, Landroidx/camera/camera2/compat/quirk/PreviewUnderExposureQuirk;

    .line 113
    .line 114
    invoke-static {p2}, Lro;->a(Ljava/lang/Class;)Lase;

    .line 115
    .line 116
    .line 117
    move-result-object p2

    .line 118
    if-eqz p2, :cond_5

    .line 119
    .line 120
    move v1, v7

    .line 121
    :cond_5
    iput v1, v2, Lrdr;->b:I

    .line 122
    .line 123
    goto :goto_2

    .line 124
    :cond_6
    iput v7, v2, Lrdr;->b:I

    .line 125
    .line 126
    goto :goto_2

    .line 127
    :cond_7
    if-eq p2, v6, :cond_8

    .line 128
    .line 129
    move v5, v6

    .line 130
    :cond_8
    iput v5, v2, Lrdr;->b:I

    .line 131
    .line 132
    :goto_2
    sget-object p2, Latk;->p:Laqw;

    .line 133
    .line 134
    invoke-virtual {v2}, Lrdr;->g()Laqv;

    .line 135
    .line 136
    .line 137
    move-result-object v1

    .line 138
    invoke-virtual {v0, p2, v1}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 139
    .line 140
    .line 141
    sget-object p2, Latk;->r:Laqw;

    .line 142
    .line 143
    sget-object v1, Latm;->a:Latm;

    .line 144
    .line 145
    if-ne p1, v1, :cond_9

    .line 146
    .line 147
    sget-object v1, Lps;->b:Lps;

    .line 148
    .line 149
    goto :goto_3

    .line 150
    :cond_9
    sget-object v1, Lpq;->a:Lpq;

    .line 151
    .line 152
    :goto_3
    invoke-virtual {v0, p2, v1}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    sget-object p2, Latk;->q:Laqw;

    .line 156
    .line 157
    sget-object v1, Lpr;->a:Lpr;

    .line 158
    .line 159
    invoke-virtual {v0, p2, v1}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 160
    .line 161
    .line 162
    sget-object p2, Latm;->b:Latm;

    .line 163
    .line 164
    if-ne p1, p2, :cond_a

    .line 165
    .line 166
    iget-boolean p1, p0, Lpt;->b:Z

    .line 167
    .line 168
    if-nez p1, :cond_a

    .line 169
    .line 170
    iget-object p1, p0, Lpt;->c:Lva;

    .line 171
    .line 172
    invoke-virtual {p1}, Lva;->b()Landroid/util/Size;

    .line 173
    .line 174
    .line 175
    move-result-object p1

    .line 176
    sget-object p2, Larq;->O:Laqw;

    .line 177
    .line 178
    invoke-virtual {v0, p2, p1}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 179
    .line 180
    .line 181
    :cond_a
    iget-object p0, p0, Lpt;->c:Lva;

    .line 182
    .line 183
    sget-object p1, Larq;->J:Laqw;

    .line 184
    .line 185
    invoke-virtual {p0, v7}, Lva;->c(Z)Landroid/view/Display;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    invoke-virtual {p0}, Landroid/view/Display;->getRotation()I

    .line 190
    .line 191
    .line 192
    move-result p0

    .line 193
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    invoke-virtual {v0, p1, p0}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 198
    .line 199
    .line 200
    invoke-static {v0}, Lasc;->f(Laqz;)Lasc;

    .line 201
    .line 202
    .line 203
    move-result-object p0

    .line 204
    const-string p1, "from(...)"

    .line 205
    .line 206
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 207
    .line 208
    .line 209
    return-object p0
.end method
