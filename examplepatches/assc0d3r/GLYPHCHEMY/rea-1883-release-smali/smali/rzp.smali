.class public Lrzp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;
.implements Lryi;


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Lqhw;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iput-object v0, p0, Lrzp;->a:Landroid/content/Context;

    .line 9
    .line 10
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    iput-object p1, p0, Lrzp;->b:Lqhw;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final a()Lwyx;
    .locals 12

    .line 1
    invoke-static {}, Lryh;->a()Lymc;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "NEBULAE_MATERIALIZER"

    .line 6
    .line 7
    iput-object v1, v0, Lymc;->a:Ljava/lang/Object;

    .line 8
    .line 9
    const-string v1, "^/native/.*"

    .line 10
    .line 11
    iput-object v1, v0, Lymc;->d:Ljava/lang/Object;

    .line 12
    .line 13
    new-instance v1, Lreg;

    .line 14
    .line 15
    const/4 v2, 0x4

    .line 16
    invoke-direct {v1, p0, v2}, Lreg;-><init>(Ljava/lang/Object;I)V

    .line 17
    .line 18
    .line 19
    iput-object v1, v0, Lymc;->c:Ljava/lang/Object;

    .line 20
    .line 21
    invoke-virtual {v0}, Lymc;->l()Lryh;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    invoke-static {}, Lryh;->a()Lymc;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    const-string v1, "NEBULAE_CENSUS_MATERIALIZER"

    .line 30
    .line 31
    iput-object v1, v0, Lymc;->a:Ljava/lang/Object;

    .line 32
    .line 33
    const-string v1, "^/nebulae/census$"

    .line 34
    .line 35
    iput-object v1, v0, Lymc;->d:Ljava/lang/Object;

    .line 36
    .line 37
    new-instance v1, Lreg;

    .line 38
    .line 39
    const/4 v4, 0x5

    .line 40
    invoke-direct {v1, p0, v4}, Lreg;-><init>(Ljava/lang/Object;I)V

    .line 41
    .line 42
    .line 43
    iput-object v1, v0, Lymc;->c:Ljava/lang/Object;

    .line 44
    .line 45
    invoke-virtual {v0}, Lymc;->l()Lryh;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    invoke-static {}, Lryh;->a()Lymc;

    .line 50
    .line 51
    .line 52
    move-result-object v1

    .line 53
    const-string v5, "NEBULAE_METRICS_MATERIALIZER"

    .line 54
    .line 55
    iput-object v5, v1, Lymc;->a:Ljava/lang/Object;

    .line 56
    .line 57
    const-string v5, "^/nebulae/metrics$"

    .line 58
    .line 59
    iput-object v5, v1, Lymc;->d:Ljava/lang/Object;

    .line 60
    .line 61
    new-instance v5, Lrzm;

    .line 62
    .line 63
    const/4 v6, 0x3

    .line 64
    invoke-direct {v5, v6}, Lrzm;-><init>(I)V

    .line 65
    .line 66
    .line 67
    iput-object v5, v1, Lymc;->c:Ljava/lang/Object;

    .line 68
    .line 69
    invoke-virtual {v1}, Lymc;->l()Lryh;

    .line 70
    .line 71
    .line 72
    move-result-object v5

    .line 73
    invoke-static {}, Lryh;->a()Lymc;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    const-string v6, "WRITING_TOOLS_MATERIALIZER"

    .line 78
    .line 79
    iput-object v6, v1, Lymc;->a:Ljava/lang/Object;

    .line 80
    .line 81
    const-string v6, "^/nebulae/writing_tools$"

    .line 82
    .line 83
    iput-object v6, v1, Lymc;->d:Ljava/lang/Object;

    .line 84
    .line 85
    new-instance v6, Lrzm;

    .line 86
    .line 87
    invoke-direct {v6, v2}, Lrzm;-><init>(I)V

    .line 88
    .line 89
    .line 90
    iput-object v6, v1, Lymc;->c:Ljava/lang/Object;

    .line 91
    .line 92
    invoke-virtual {v1}, Lymc;->l()Lryh;

    .line 93
    .line 94
    .line 95
    move-result-object v6

    .line 96
    invoke-static {}, Lryh;->a()Lymc;

    .line 97
    .line 98
    .line 99
    move-result-object v1

    .line 100
    const-string v2, "HANDWRITING_MATERIALIZER"

    .line 101
    .line 102
    iput-object v2, v1, Lymc;->a:Ljava/lang/Object;

    .line 103
    .line 104
    const-string v2, "^/nebulae/handwriting$"

    .line 105
    .line 106
    iput-object v2, v1, Lymc;->d:Ljava/lang/Object;

    .line 107
    .line 108
    new-instance v2, Lrzm;

    .line 109
    .line 110
    invoke-direct {v2, v4}, Lrzm;-><init>(I)V

    .line 111
    .line 112
    .line 113
    iput-object v2, v1, Lymc;->c:Ljava/lang/Object;

    .line 114
    .line 115
    invoke-virtual {v1}, Lymc;->l()Lryh;

    .line 116
    .line 117
    .line 118
    move-result-object v7

    .line 119
    invoke-static {}, Lryh;->a()Lymc;

    .line 120
    .line 121
    .line 122
    move-result-object v1

    .line 123
    const-string v2, "CONVERSATION_MATERIALIZER"

    .line 124
    .line 125
    iput-object v2, v1, Lymc;->a:Ljava/lang/Object;

    .line 126
    .line 127
    const-string v2, "^/nebulae/conversation$"

    .line 128
    .line 129
    iput-object v2, v1, Lymc;->d:Ljava/lang/Object;

    .line 130
    .line 131
    new-instance v2, Lrzm;

    .line 132
    .line 133
    const/4 v4, 0x6

    .line 134
    invoke-direct {v2, v4}, Lrzm;-><init>(I)V

    .line 135
    .line 136
    .line 137
    iput-object v2, v1, Lymc;->c:Ljava/lang/Object;

    .line 138
    .line 139
    invoke-virtual {v1}, Lymc;->l()Lryh;

    .line 140
    .line 141
    .line 142
    move-result-object v8

    .line 143
    invoke-static {}, Lryh;->a()Lymc;

    .line 144
    .line 145
    .line 146
    move-result-object v1

    .line 147
    const-string v2, "CONVERSATION_CONTEXT_MATERIALIZER"

    .line 148
    .line 149
    iput-object v2, v1, Lymc;->a:Ljava/lang/Object;

    .line 150
    .line 151
    const-string v2, "^/nebulae/conversation_context$"

    .line 152
    .line 153
    iput-object v2, v1, Lymc;->d:Ljava/lang/Object;

    .line 154
    .line 155
    new-instance v2, Lreg;

    .line 156
    .line 157
    invoke-direct {v2, p0, v4}, Lreg;-><init>(Ljava/lang/Object;I)V

    .line 158
    .line 159
    .line 160
    iput-object v2, v1, Lymc;->c:Ljava/lang/Object;

    .line 161
    .line 162
    invoke-virtual {v1}, Lymc;->l()Lryh;

    .line 163
    .line 164
    .line 165
    move-result-object v9

    .line 166
    invoke-static {}, Lryh;->a()Lymc;

    .line 167
    .line 168
    .line 169
    move-result-object v1

    .line 170
    const-string v2, "EMOJI_PREDICTION_EVAL_MATERIALIZER"

    .line 171
    .line 172
    iput-object v2, v1, Lymc;->a:Ljava/lang/Object;

    .line 173
    .line 174
    const-string v2, "^/nebulae/emoji_prediction_eval$"

    .line 175
    .line 176
    iput-object v2, v1, Lymc;->d:Ljava/lang/Object;

    .line 177
    .line 178
    new-instance v2, Lreg;

    .line 179
    .line 180
    const/4 v4, 0x7

    .line 181
    invoke-direct {v2, p0, v4}, Lreg;-><init>(Ljava/lang/Object;I)V

    .line 182
    .line 183
    .line 184
    iput-object v2, v1, Lymc;->c:Ljava/lang/Object;

    .line 185
    .line 186
    invoke-virtual {v1}, Lymc;->l()Lryh;

    .line 187
    .line 188
    .line 189
    move-result-object v10

    .line 190
    invoke-static {}, Lryh;->a()Lymc;

    .line 191
    .line 192
    .line 193
    move-result-object v1

    .line 194
    const-string v2, "SESSION_SNAPSHOT_STATE_REPORT_MATERIALIZER"

    .line 195
    .line 196
    iput-object v2, v1, Lymc;->a:Ljava/lang/Object;

    .line 197
    .line 198
    const-string v2, "^/session_snapshot/state_report$"

    .line 199
    .line 200
    iput-object v2, v1, Lymc;->d:Ljava/lang/Object;

    .line 201
    .line 202
    new-instance v2, Lreg;

    .line 203
    .line 204
    const/16 v4, 0x8

    .line 205
    .line 206
    invoke-direct {v2, p0, v4}, Lreg;-><init>(Ljava/lang/Object;I)V

    .line 207
    .line 208
    .line 209
    iput-object v2, v1, Lymc;->c:Ljava/lang/Object;

    .line 210
    .line 211
    invoke-virtual {v1}, Lymc;->l()Lryh;

    .line 212
    .line 213
    .line 214
    move-result-object v11

    .line 215
    move-object v4, v0

    .line 216
    invoke-static/range {v3 .. v11}, Lwyx;->y(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    return-object p0
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 6
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    const/4 p1, 0x0

    .line 2
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 0

    .line 1
    const-string p0, "NebulaeMaterializerProvider$ProviderModule.onCreate"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    const-string p0, "native-materializer-jni"

    .line 7
    .line 8
    const/4 p1, 0x0

    .line 9
    invoke-static {p0, p1}, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->c(Ljava/lang/String;Z)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 10
    .line 11
    .line 12
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 13
    .line 14
    .line 15
    return-void

    .line 16
    :catchall_0
    move-exception p0

    .line 17
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 18
    .line 19
    .line 20
    throw p0
.end method

.method public final gc()V
    .locals 0

    .line 1
    const-string p0, "NebulaeMaterializerProvider$ProviderModule.onDestroy"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
