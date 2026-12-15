.class public final synthetic Lizi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqpl;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lizi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lizi;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic ei(Ljava/lang/Class;)V
    .locals 0

    .line 1
    iget p0, p0, Lizi;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_4

    .line 4
    .line 5
    const/4 p1, 0x1

    .line 6
    if-eq p0, p1, :cond_3

    .line 7
    .line 8
    const/4 p1, 0x2

    .line 9
    if-eq p0, p1, :cond_2

    .line 10
    .line 11
    const/4 p1, 0x3

    .line 12
    if-eq p0, p1, :cond_1

    .line 13
    .line 14
    const/4 p1, 0x4

    .line 15
    if-eq p0, p1, :cond_0

    .line 16
    .line 17
    const-string p0, "GoogleInputMethodService$$ExternalSyntheticLambda2.onClear"

    .line 18
    .line 19
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const-string p0, "GoogleInputMethodService$$ExternalSyntheticLambda1.onClear"

    .line 27
    .line 28
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    const-string p0, "InputBundleManager$$ExternalSyntheticLambda2.onClear"

    .line 36
    .line 37
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_2
    const-string p0, "AccessPointNewUserChecker$$ExternalSyntheticLambda1.onClear"

    .line 45
    .line 46
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_3
    const-string p0, "NgaExtension$$ExternalSyntheticLambda3.onClear"

    .line 54
    .line 55
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 59
    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_4
    const-string p0, "AbstractSearchExtension$$ExternalSyntheticLambda4.onClear"

    .line 63
    .line 64
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 68
    .line 69
    .line 70
    :goto_0
    return-void
.end method

.method public final ej(Lqph;)V
    .locals 4

    .line 1
    iget v0, p0, Lizi;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_5

    .line 5
    .line 6
    const/4 v2, 0x1

    .line 7
    if-eq v0, v2, :cond_4

    .line 8
    .line 9
    const/4 v2, 0x2

    .line 10
    if-eq v0, v2, :cond_3

    .line 11
    .line 12
    const/4 v2, 0x3

    .line 13
    if-eq v0, v2, :cond_1

    .line 14
    .line 15
    const/4 v2, 0x4

    .line 16
    if-eq v0, v2, :cond_0

    .line 17
    .line 18
    const-string v0, "GoogleInputMethodService$$ExternalSyntheticLambda2.onReceive"

    .line 19
    .line 20
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    :try_start_0
    iget-object p0, p0, Lizi;->a:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p1, Lplu;

    .line 26
    .line 27
    check-cast p0, Lpki;

    .line 28
    .line 29
    invoke-virtual {p0, v1}, Lpki;->requestHideSelf(I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 30
    .line 31
    .line 32
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 33
    .line 34
    .line 35
    return-void

    .line 36
    :catchall_0
    move-exception p0

    .line 37
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 38
    .line 39
    .line 40
    throw p0

    .line 41
    :cond_0
    const-string v0, "GoogleInputMethodService$$ExternalSyntheticLambda1.onReceive"

    .line 42
    .line 43
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    :try_start_1
    iget-object p0, p0, Lizi;->a:Ljava/lang/Object;

    .line 47
    .line 48
    check-cast p1, Lplv;

    .line 49
    .line 50
    iget-boolean v0, p1, Lplv;->a:Z

    .line 51
    .line 52
    iget-boolean p1, p1, Lplv;->b:Z

    .line 53
    .line 54
    check-cast p0, Lpki;

    .line 55
    .line 56
    invoke-virtual {p0, v0, p1}, Lpki;->ar(ZZ)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 57
    .line 58
    .line 59
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 60
    .line 61
    .line 62
    return-void

    .line 63
    :catchall_1
    move-exception p0

    .line 64
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 65
    .line 66
    .line 67
    throw p0

    .line 68
    :cond_1
    const-string v0, "InputBundleManager$$ExternalSyntheticLambda2.onReceive"

    .line 69
    .line 70
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    :try_start_2
    iget-object p0, p0, Lizi;->a:Ljava/lang/Object;

    .line 74
    .line 75
    check-cast p1, Lrjo;

    .line 76
    .line 77
    move-object p1, p0

    .line 78
    check-cast p1, Lped;

    .line 79
    .line 80
    iget-object p1, p1, Lped;->d:Ljava/util/ArrayList;

    .line 81
    .line 82
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 83
    .line 84
    .line 85
    move-result v0

    .line 86
    :goto_0
    if-ge v1, v0, :cond_2

    .line 87
    .line 88
    invoke-interface {p1, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v2

    .line 92
    check-cast v2, Lpea;

    .line 93
    .line 94
    move-object v3, p0

    .line 95
    check-cast v3, Lped;

    .line 96
    .line 97
    iget-object v3, v3, Lped;->e:Lqge;

    .line 98
    .line 99
    invoke-virtual {v2, v3}, Lpea;->H(Lqge;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 100
    .line 101
    .line 102
    add-int/lit8 v1, v1, 0x1

    .line 103
    .line 104
    goto :goto_0

    .line 105
    :cond_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 106
    .line 107
    .line 108
    goto :goto_1

    .line 109
    :catchall_2
    move-exception p0

    .line 110
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 111
    .line 112
    .line 113
    throw p0

    .line 114
    :cond_3
    const-string v0, "AccessPointNewUserChecker$$ExternalSyntheticLambda1.onReceive"

    .line 115
    .line 116
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    :try_start_3
    iget-object p0, p0, Lizi;->a:Ljava/lang/Object;

    .line 120
    .line 121
    check-cast p1, Lnfp;

    .line 122
    .line 123
    check-cast p0, Lmxn;

    .line 124
    .line 125
    invoke-virtual {p0}, Lmxn;->a()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 126
    .line 127
    .line 128
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 129
    .line 130
    .line 131
    goto :goto_1

    .line 132
    :catchall_3
    move-exception p0

    .line 133
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 134
    .line 135
    .line 136
    throw p0

    .line 137
    :cond_4
    const-string v0, "NgaExtension$$ExternalSyntheticLambda3.onReceive"

    .line 138
    .line 139
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 140
    .line 141
    .line 142
    :try_start_4
    iget-object p0, p0, Lizi;->a:Ljava/lang/Object;

    .line 143
    .line 144
    check-cast p1, Lqor;

    .line 145
    .line 146
    iget-object p1, p1, Lqor;->a:Lkyl;

    .line 147
    .line 148
    check-cast p0, Liqf;

    .line 149
    .line 150
    invoke-virtual {p0, p1}, Liqf;->l(Lkyl;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 151
    .line 152
    .line 153
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 154
    .line 155
    .line 156
    goto :goto_1

    .line 157
    :catchall_4
    move-exception p0

    .line 158
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 159
    .line 160
    .line 161
    throw p0

    .line 162
    :cond_5
    const-string v0, "AbstractSearchExtension$$ExternalSyntheticLambda4.onReceive"

    .line 163
    .line 164
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 165
    .line 166
    .line 167
    :try_start_5
    iget-object p0, p0, Lizi;->a:Ljava/lang/Object;

    .line 168
    .line 169
    check-cast p1, Ljwv;

    .line 170
    .line 171
    iget-object p1, p1, Ljwv;->b:Ljava/lang/String;

    .line 172
    .line 173
    move-object v0, p0

    .line 174
    check-cast v0, Lizj;

    .line 175
    .line 176
    invoke-virtual {v0}, Lizj;->ag()Ljwu;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    invoke-virtual {v0, p1}, Ljwu;->b(Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    move-object p1, p0

    .line 184
    check-cast p1, Lizj;

    .line 185
    .line 186
    iget-object p1, p1, Lizj;->e:Lpnp;

    .line 187
    .line 188
    if-eqz p1, :cond_6

    .line 189
    .line 190
    invoke-interface {p1}, Lpnp;->Z()Lpni;

    .line 191
    .line 192
    .line 193
    move-result-object p1

    .line 194
    if-eqz p1, :cond_6

    .line 195
    .line 196
    check-cast p0, Lizj;

    .line 197
    .line 198
    invoke-virtual {p0}, Lizj;->ao()Ljava/util/List;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    const/4 v0, 0x0

    .line 203
    invoke-interface {p1, p0, v0, v1}, Lpni;->c(Ljava/util/List;Lozm;Z)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_5

    .line 204
    .line 205
    .line 206
    :cond_6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 207
    .line 208
    .line 209
    :goto_1
    return-void

    .line 210
    :catchall_5
    move-exception p0

    .line 211
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 212
    .line 213
    .line 214
    throw p0
.end method
