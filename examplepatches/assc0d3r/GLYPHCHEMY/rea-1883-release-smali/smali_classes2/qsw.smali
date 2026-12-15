.class public final synthetic Lqsw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqtd;


# instance fields
.field public final synthetic a:Ljava/lang/String;

.field public final synthetic b:Ljnn;


# direct methods
.method public synthetic constructor <init>(Ljnn;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqsw;->b:Ljnn;

    .line 5
    .line 6
    const-string p1, "android.permission.CAMERA"

    .line 7
    .line 8
    iput-object p1, p0, Lqsw;->a:Ljava/lang/String;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Ljava/util/Map;Lncz;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lqsw;->a:Ljava/lang/String;

    .line 2
    .line 3
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 4
    .line 5
    invoke-static {p1, v0, v1}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    check-cast p1, Ljava/lang/Boolean;

    .line 10
    .line 11
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    iget-object p0, p0, Lqsw;->b:Ljnn;

    .line 16
    .line 17
    const/4 v0, 0x1

    .line 18
    const-string v1, "OcrCaptureExtension.java"

    .line 19
    .line 20
    const-string v2, "com/google/android/apps/inputmethod/libs/search/ocr/OcrCaptureExtension"

    .line 21
    .line 22
    const/4 v3, 0x0

    .line 23
    if-eqz p1, :cond_2

    .line 24
    .line 25
    iget-object p0, p0, Ljnn;->g:Ljob;

    .line 26
    .line 27
    iget-object p0, p0, Ljob;->b:Ljok;

    .line 28
    .line 29
    const-string p1, "onPermissionGranted"

    .line 30
    .line 31
    if-eqz p0, :cond_0

    .line 32
    .line 33
    sget-object p2, Ljob;->a:Lxhg;

    .line 34
    .line 35
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    check-cast p2, Lxhd;

    .line 40
    .line 41
    const/16 v0, 0x75

    .line 42
    .line 43
    invoke-interface {p2, v2, p1, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    check-cast p1, Lxhd;

    .line 48
    .line 49
    const-string p2, "onPermissionGranted(): Keyboard already active"

    .line 50
    .line 51
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p0}, Ljok;->f()V

    .line 55
    .line 56
    .line 57
    return-void

    .line 58
    :cond_0
    if-nez p2, :cond_1

    .line 59
    .line 60
    sget-object p0, Ljob;->a:Lxhg;

    .line 61
    .line 62
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    check-cast p0, Lxhd;

    .line 67
    .line 68
    const/16 p2, 0x7d

    .line 69
    .line 70
    invoke-interface {p0, v2, p1, p2, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    check-cast p0, Lxhd;

    .line 75
    .line 76
    const-string p1, "onPermissionGranted(): No transition delegate available"

    .line 77
    .line 78
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_1
    sget-object p0, Ljob;->a:Lxhg;

    .line 83
    .line 84
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    check-cast p0, Lxhd;

    .line 89
    .line 90
    const/16 v4, 0x80

    .line 91
    .line 92
    invoke-interface {p0, v2, p1, v4, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    check-cast p0, Lxhd;

    .line 97
    .line 98
    const-string p1, "onPermissionGranted(): Waiting for next activation"

    .line 99
    .line 100
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    const/4 p0, 0x2

    .line 104
    new-array p0, p0, [Lncw;

    .line 105
    .line 106
    new-instance p1, Lqgf;

    .line 107
    .line 108
    sget-object v1, Lhab;->g:Lqge;

    .line 109
    .line 110
    invoke-direct {p1, v1}, Lqgf;-><init>(Lqge;)V

    .line 111
    .line 112
    .line 113
    invoke-static {p1}, Lncw;->a(Lqgf;)Lncw;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    aput-object p1, p0, v3

    .line 118
    .line 119
    const-class p1, Lcom/google/android/apps/inputmethod/libs/search/ocr/IOcrEntryPointOpenableExtension;

    .line 120
    .line 121
    new-instance v1, Lncw;

    .line 122
    .line 123
    new-instance v2, Lqey;

    .line 124
    .line 125
    const/4 v3, 0x0

    .line 126
    const v4, 0x7fffffff

    .line 127
    .line 128
    .line 129
    const/16 v5, -0x274c

    .line 130
    .line 131
    invoke-direct {v2, v5, v3, p1, v4}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 132
    .line 133
    .line 134
    invoke-static {v2}, Lojj;->d(Lqey;)Lojj;

    .line 135
    .line 136
    .line 137
    move-result-object p1

    .line 138
    invoke-direct {v1, p1}, Lncw;-><init>(Lojj;)V

    .line 139
    .line 140
    .line 141
    aput-object v1, p0, v0

    .line 142
    .line 143
    invoke-virtual {p2, p0}, Lncz;->a([Lncw;)V

    .line 144
    .line 145
    .line 146
    goto :goto_0

    .line 147
    :cond_2
    iget-object p1, p0, Ljnn;->b:Landroid/content/Context;

    .line 148
    .line 149
    const p2, 0x7f140152

    .line 150
    .line 151
    .line 152
    new-array v4, v3, [Ljava/lang/Object;

    .line 153
    .line 154
    invoke-static {p1, v3, p2, v4}, Lnrp;->aj(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 155
    .line 156
    .line 157
    iget-object p0, p0, Ljnn;->g:Ljob;

    .line 158
    .line 159
    sget-object p1, Ljob;->a:Lxhg;

    .line 160
    .line 161
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 162
    .line 163
    .line 164
    move-result-object p1

    .line 165
    check-cast p1, Lxhd;

    .line 166
    .line 167
    const-string p2, "onPermissionDenied"

    .line 168
    .line 169
    const/16 v4, 0x90

    .line 170
    .line 171
    invoke-interface {p1, v2, p2, v4, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 172
    .line 173
    .line 174
    move-result-object p1

    .line 175
    check-cast p1, Lxhd;

    .line 176
    .line 177
    const-string p2, "onPermissionDenied()"

    .line 178
    .line 179
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 180
    .line 181
    .line 182
    iget-object p0, p0, Ljob;->b:Ljok;

    .line 183
    .line 184
    if-eqz p0, :cond_3

    .line 185
    .line 186
    invoke-virtual {p0}, Ljok;->i()V

    .line 187
    .line 188
    .line 189
    sget-object p1, Ljow;->a:Ljow;

    .line 190
    .line 191
    const-wide/16 v1, 0x0

    .line 192
    .line 193
    invoke-virtual {p0, v1, v2}, Ljok;->a(J)Lxtj;

    .line 194
    .line 195
    .line 196
    move-result-object p2

    .line 197
    new-array v0, v0, [Ljava/lang/Object;

    .line 198
    .line 199
    aput-object p2, v0, v3

    .line 200
    .line 201
    iget-object p0, p0, Ljok;->m:Lqhw;

    .line 202
    .line 203
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 204
    .line 205
    .line 206
    :cond_3
    :goto_0
    return-void
.end method
