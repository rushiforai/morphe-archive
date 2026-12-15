.class public final synthetic Lnsf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Supplier;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lnsf;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string p1, ""

    .line 7
    .line 8
    iput-object p1, p0, Lnsf;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 11
    iput p2, p0, Lnsf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnsf;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Lnsf;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lnsf;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-object p0

    .line 9
    :pswitch_0
    sget-object v0, Lszy;->a:Lxhg;

    .line 10
    .line 11
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lxhd;

    .line 16
    .line 17
    const/16 v1, 0xff

    .line 18
    .line 19
    const-string v2, "EducationManagerImpl.java"

    .line 20
    .line 21
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/EducationManagerImpl"

    .line 22
    .line 23
    const-string v4, "showMultilangTooltip"

    .line 24
    .line 25
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Lxhd;

    .line 30
    .line 31
    const-string v1, "Showing multilang tooltip. [SD]"

    .line 32
    .line 33
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    iget-object p0, p0, Lnsf;->a:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast p0, Lszy;

    .line 39
    .line 40
    iget-object p0, p0, Lszy;->b:Labso;

    .line 41
    .line 42
    invoke-interface {p0}, Labso;->get()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    check-cast p0, Ltaa;

    .line 47
    .line 48
    invoke-interface {p0}, Ltaa;->g()Letb;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    return-object p0

    .line 53
    :pswitch_1
    iget-object p0, p0, Lnsf;->a:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast p0, Lszy;

    .line 56
    .line 57
    iget-object p0, p0, Lszy;->b:Labso;

    .line 58
    .line 59
    invoke-interface {p0}, Labso;->get()Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    check-cast p0, Ltaa;

    .line 64
    .line 65
    invoke-interface {p0}, Ltaa;->i()Letb;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    return-object p0

    .line 70
    :pswitch_2
    iget-object p0, p0, Lnsf;->a:Ljava/lang/Object;

    .line 71
    .line 72
    check-cast p0, Lszy;

    .line 73
    .line 74
    iget-object p0, p0, Lszy;->b:Labso;

    .line 75
    .line 76
    invoke-interface {p0}, Labso;->get()Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    check-cast p0, Ltaa;

    .line 81
    .line 82
    invoke-interface {p0}, Ltaa;->k()Letb;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    return-object p0

    .line 87
    :pswitch_3
    iget-object p0, p0, Lnsf;->a:Ljava/lang/Object;

    .line 88
    .line 89
    check-cast p0, Lszy;

    .line 90
    .line 91
    iget-object p0, p0, Lszy;->b:Labso;

    .line 92
    .line 93
    invoke-interface {p0}, Labso;->get()Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    check-cast p0, Ltaa;

    .line 98
    .line 99
    invoke-interface {p0}, Ltaa;->j()Letb;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    return-object p0

    .line 104
    :pswitch_4
    iget-object p0, p0, Lnsf;->a:Ljava/lang/Object;

    .line 105
    .line 106
    check-cast p0, Lszy;

    .line 107
    .line 108
    iget-object p0, p0, Lszy;->b:Labso;

    .line 109
    .line 110
    invoke-interface {p0}, Labso;->get()Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    check-cast p0, Ltaa;

    .line 115
    .line 116
    invoke-interface {p0}, Ltaa;->h()Letb;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    return-object p0

    .line 121
    :pswitch_5
    iget-object p0, p0, Lnsf;->a:Ljava/lang/Object;

    .line 122
    .line 123
    check-cast p0, Lsqt;

    .line 124
    .line 125
    iget-object p0, p0, Lsqt;->b:Landroid/content/Context;

    .line 126
    .line 127
    invoke-static {p0}, Lmrb;->s(Landroid/content/Context;)Z

    .line 128
    .line 129
    .line 130
    move-result p0

    .line 131
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    goto :goto_0

    .line 136
    :pswitch_6
    sget-object v0, Lshf;->a:Lxhg;

    .line 137
    .line 138
    iget-object p0, p0, Lnsf;->a:Ljava/lang/Object;

    .line 139
    .line 140
    check-cast p0, Landroid/content/Context;

    .line 141
    .line 142
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    const-class v0, Lsjz;

    .line 147
    .line 148
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 149
    .line 150
    .line 151
    move-result-object p0

    .line 152
    check-cast p0, Lsjz;

    .line 153
    .line 154
    goto :goto_0

    .line 155
    :pswitch_7
    sget-object v0, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->d:Lxhg;

    .line 156
    .line 157
    iget-object p0, p0, Lnsf;->a:Ljava/lang/Object;

    .line 158
    .line 159
    check-cast p0, Landroid/content/Context;

    .line 160
    .line 161
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    const-class v0, Lsbz;

    .line 166
    .line 167
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->l(Ljava/lang/Class;)Z

    .line 168
    .line 169
    .line 170
    move-result p0

    .line 171
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    goto :goto_0

    .line 176
    :pswitch_8
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 177
    .line 178
    .line 179
    move-result-object p0

    .line 180
    invoke-static {p0}, Lsdb;->a(Lj$/time/Instant;)Ljava/lang/String;

    .line 181
    .line 182
    .line 183
    move-result-object p0

    .line 184
    goto :goto_0

    .line 185
    :pswitch_9
    iget-object p0, p0, Lnsf;->a:Ljava/lang/Object;

    .line 186
    .line 187
    check-cast p0, Landroid/content/Context;

    .line 188
    .line 189
    invoke-static {p0}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 190
    .line 191
    .line 192
    move-result-object p0

    .line 193
    goto :goto_0

    .line 194
    :pswitch_a
    iget-object p0, p0, Lnsf;->a:Ljava/lang/Object;

    .line 195
    .line 196
    check-cast p0, Lcgs;

    .line 197
    .line 198
    invoke-virtual {p0}, Lcgs;->n()Landroidx/preference/PreferenceScreen;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    goto :goto_0

    .line 203
    :pswitch_b
    iget-object p0, p0, Lnsf;->a:Ljava/lang/Object;

    .line 204
    .line 205
    goto :goto_0

    .line 206
    :pswitch_c
    iget-object p0, p0, Lnsf;->a:Ljava/lang/Object;

    .line 207
    .line 208
    sget v0, Lqvc;->a:I

    .line 209
    .line 210
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 211
    .line 212
    .line 213
    move-result-object v0

    .line 214
    invoke-virtual {v0}, Lnqa;->c()Lycf;

    .line 215
    .line 216
    .line 217
    move-result-object v0

    .line 218
    check-cast p0, Landroid/content/Context;

    .line 219
    .line 220
    invoke-static {p0, v0}, Lrfl;->t(Landroid/content/Context;Ljava/util/concurrent/Executor;)Lacbh;

    .line 221
    .line 222
    .line 223
    move-result-object p0

    .line 224
    goto :goto_0

    .line 225
    :pswitch_d
    iget-object p0, p0, Lnsf;->a:Ljava/lang/Object;

    .line 226
    .line 227
    check-cast p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/LifecycleKeyboard;

    .line 228
    .line 229
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/LifecycleKeyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 230
    .line 231
    if-nez p0, :cond_0

    .line 232
    .line 233
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 234
    .line 235
    const-string v0, "editorInfo is null"

    .line 236
    .line 237
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 238
    .line 239
    .line 240
    throw p0

    .line 241
    :pswitch_e
    iget-object p0, p0, Lnsf;->a:Ljava/lang/Object;

    .line 242
    .line 243
    check-cast p0, Ljhr;

    .line 244
    .line 245
    invoke-virtual {p0}, Ljhr;->b()Lorm;

    .line 246
    .line 247
    .line 248
    move-result-object p0

    .line 249
    goto :goto_0

    .line 250
    :pswitch_f
    iget-object p0, p0, Lnsf;->a:Ljava/lang/Object;

    .line 251
    .line 252
    check-cast p0, Ljhr;

    .line 253
    .line 254
    invoke-virtual {p0}, Ljhr;->a()Lorm;

    .line 255
    .line 256
    .line 257
    move-result-object p0

    .line 258
    :cond_0
    :goto_0
    return-object p0

    .line 259
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
