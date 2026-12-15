.class public final Lsxo;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field private static final m:Lvki;


# instance fields
.field public final b:Lsxy;

.field public final c:Ladci;

.field public final d:Lsxl;

.field public final e:Ljava/lang/String;

.field private final f:Labso;

.field private final g:Lszd;

.field private final h:Lsxt;

.field private final i:Ltkh;

.field private final j:Lsxq;

.field private final k:J

.field private final l:Ljava/util/concurrent/atomic/AtomicBoolean;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lvki;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lsxo;->m:Lvki;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/interaction/Interaction"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lsxo;->a:Lxhg;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Llhc;Labso;Lsxy;Lszd;Lsxt;Ltkh;Ladci;Lsxq;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "idSequence"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-nez p2, :cond_1

    .line 9
    .line 10
    const-string v0, "dictationManager"

    .line 11
    .line 12
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    if-nez p3, :cond_2

    .line 16
    .line 17
    const-string v0, "keyboardEventHandler"

    .line 18
    .line 19
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    :cond_2
    if-nez p4, :cond_3

    .line 23
    .line 24
    const-string v0, "keyboardStateTailNotifier"

    .line 25
    .line 26
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    :cond_3
    if-nez p6, :cond_4

    .line 30
    .line 31
    const-string v0, "assistantEvents"

    .line 32
    .line 33
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    :cond_4
    if-nez p7, :cond_5

    .line 37
    .line 38
    const-string v0, "lightweightScope"

    .line 39
    .line 40
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    :cond_5
    if-nez p8, :cond_6

    .line 44
    .line 45
    const-string v0, "interactionManager"

    .line 46
    .line 47
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    :cond_6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 51
    .line 52
    .line 53
    iput-object p2, p0, Lsxo;->f:Labso;

    .line 54
    .line 55
    iput-object p3, p0, Lsxo;->b:Lsxy;

    .line 56
    .line 57
    iput-object p4, p0, Lsxo;->g:Lszd;

    .line 58
    .line 59
    iput-object p5, p0, Lsxo;->h:Lsxt;

    .line 60
    .line 61
    iput-object p6, p0, Lsxo;->i:Ltkh;

    .line 62
    .line 63
    iput-object p7, p0, Lsxo;->c:Ladci;

    .line 64
    .line 65
    iput-object p8, p0, Lsxo;->j:Lsxq;

    .line 66
    .line 67
    iget-object p1, p1, Llhc;->a:Ljava/lang/Object;

    .line 68
    .line 69
    check-cast p1, Ljava/util/concurrent/atomic/AtomicLong;

    .line 70
    .line 71
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicLong;->incrementAndGet()J

    .line 72
    .line 73
    .line 74
    move-result-wide p1

    .line 75
    iput-wide p1, p0, Lsxo;->k:J

    .line 76
    .line 77
    new-instance p3, Lsxl;

    .line 78
    .line 79
    invoke-direct {p3, p0}, Lsxl;-><init>(Lsxo;)V

    .line 80
    .line 81
    .line 82
    iput-object p3, p0, Lsxo;->d:Lsxl;

    .line 83
    .line 84
    new-instance p3, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 85
    .line 86
    const/4 p4, 0x0

    .line 87
    invoke-direct {p3, p4}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 88
    .line 89
    .line 90
    iput-object p3, p0, Lsxo;->l:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 91
    .line 92
    new-instance p3, Ljava/lang/StringBuilder;

    .line 93
    .line 94
    const-string p4, "Interaction#"

    .line 95
    .line 96
    invoke-direct {p3, p4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {p3, p1, p2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    iput-object p1, p0, Lsxo;->e:Ljava/lang/String;

    .line 107
    .line 108
    return-void
.end method


# virtual methods
.method public final a(Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    instance-of v0, p1, Lsxm;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lsxm;

    .line 7
    .line 8
    iget v1, v0, Lsxm;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lsxm;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lsxm;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lsxm;-><init>(Lsxo;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lsxm;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lsxm;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 43
    .line 44
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    iget-object p0, p0, Lsxo;->h:Lsxt;

    .line 52
    .line 53
    invoke-virtual {p0}, Lsxt;->b()Lycb;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    iput v3, v0, Lsxm;->c:I

    .line 58
    .line 59
    invoke-static {p0, v0}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    if-eq p0, v1, :cond_3

    .line 64
    .line 65
    :goto_1
    sget-object v1, Lactx;->a:Lactx;

    .line 66
    .line 67
    :cond_3
    return-object v1
.end method

.method public final b(Lacvx;)Ljava/lang/Object;
    .locals 7

    .line 1
    instance-of v0, p1, Lsxn;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lsxn;

    .line 7
    .line 8
    iget v1, v0, Lsxn;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lsxn;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lsxn;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lsxn;-><init>(Lsxo;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lsxn;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lsxn;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto/16 :goto_1

    .line 40
    .line 41
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 42
    .line 43
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 44
    .line 45
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw p0

    .line 49
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    iget-object p1, p0, Lsxo;->l:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 53
    .line 54
    const/4 v2, 0x0

    .line 55
    invoke-virtual {p1, v2, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 56
    .line 57
    .line 58
    move-result p1

    .line 59
    if-nez p1, :cond_3

    .line 60
    .line 61
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 62
    .line 63
    return-object v1

    .line 64
    :cond_3
    sget-object p1, Lsxo;->a:Lxhg;

    .line 65
    .line 66
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    const/16 v2, 0x5b

    .line 71
    .line 72
    const-string v4, "Interaction.kt"

    .line 73
    .line 74
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/interaction/Interaction"

    .line 75
    .line 76
    const-string v6, "shutdownAndForget"

    .line 77
    .line 78
    invoke-interface {p1, v5, v6, v2, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    check-cast p1, Lxhd;

    .line 83
    .line 84
    iget-object v2, p0, Lsxo;->e:Ljava/lang/String;

    .line 85
    .line 86
    const-string v4, "Shutting down %s [SD]"

    .line 87
    .line 88
    invoke-interface {p1, v4, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 89
    .line 90
    .line 91
    iget-object p1, p0, Lsxo;->b:Lsxy;

    .line 92
    .line 93
    sget-object v2, Lsnk;->aj:Lomh;

    .line 94
    .line 95
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v2

    .line 99
    check-cast v2, Ljava/lang/Boolean;

    .line 100
    .line 101
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 102
    .line 103
    .line 104
    move-result v2

    .line 105
    if-eqz v2, :cond_4

    .line 106
    .line 107
    iget-object p1, p1, Lsxy;->l:Lsxx;

    .line 108
    .line 109
    invoke-virtual {p1}, Lsxx;->a()Z

    .line 110
    .line 111
    .line 112
    move-result p1

    .line 113
    if-eqz p1, :cond_4

    .line 114
    .line 115
    sget-object p1, Lsxy;->a:Lxhg;

    .line 116
    .line 117
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 118
    .line 119
    .line 120
    move-result-object p1

    .line 121
    check-cast p1, Lxhd;

    .line 122
    .line 123
    const/16 v2, 0xb9

    .line 124
    .line 125
    const-string v4, "KeyboardEventHandler.java"

    .line 126
    .line 127
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/interaction/KeyboardEventHandler"

    .line 128
    .line 129
    const-string v6, "onInteractionShutdown"

    .line 130
    .line 131
    invoke-interface {p1, v5, v6, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 132
    .line 133
    .line 134
    move-result-object p1

    .line 135
    check-cast p1, Lxhd;

    .line 136
    .line 137
    const-string v2, "Cancelled pending keyboard hidden on interaction shutdown. [SD]"

    .line 138
    .line 139
    invoke-interface {p1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 140
    .line 141
    .line 142
    :cond_4
    iget-object p1, p0, Lsxo;->f:Labso;

    .line 143
    .line 144
    invoke-interface {p1}, Labso;->get()Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object p1

    .line 148
    check-cast p1, Lsqi;

    .line 149
    .line 150
    sget-object v2, Lkxc;->i:Lkxc;

    .line 151
    .line 152
    invoke-virtual {p1}, Lsqi;->b()Lycb;

    .line 153
    .line 154
    .line 155
    move-result-object v4

    .line 156
    new-instance v5, Lsrt;

    .line 157
    .line 158
    invoke-direct {v5, v2, v3}, Lsrt;-><init>(Ljava/lang/Object;I)V

    .line 159
    .line 160
    .line 161
    iget-object p1, p1, Lsqi;->b:Ljava/util/concurrent/Executor;

    .line 162
    .line 163
    invoke-static {v4, v5, p1}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 164
    .line 165
    .line 166
    move-result-object p1

    .line 167
    iput v3, v0, Lsxn;->c:I

    .line 168
    .line 169
    invoke-static {p1, v0}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 170
    .line 171
    .line 172
    move-result-object p1

    .line 173
    if-eq p1, v1, :cond_6

    .line 174
    .line 175
    :goto_1
    iget-object p1, p0, Lsxo;->i:Ltkh;

    .line 176
    .line 177
    invoke-virtual {p1}, Ltkh;->a()V

    .line 178
    .line 179
    .line 180
    iget-object p1, p0, Lsxo;->j:Lsxq;

    .line 181
    .line 182
    iget-object p1, p1, Lsxq;->d:Ladjd;

    .line 183
    .line 184
    const/4 v0, 0x0

    .line 185
    invoke-virtual {p1, p0, v0}, Ladjd;->f(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 186
    .line 187
    .line 188
    move-result p1

    .line 189
    const-string v0, "forgetInteraction$<anonymous>"

    .line 190
    .line 191
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/interaction/InteractionManager"

    .line 192
    .line 193
    const-string v2, "InteractionManager.kt"

    .line 194
    .line 195
    if-eqz p1, :cond_5

    .line 196
    .line 197
    sget-object p1, Lsxq;->a:Lxhg;

    .line 198
    .line 199
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 200
    .line 201
    .line 202
    move-result-object p1

    .line 203
    const/16 v3, 0x32

    .line 204
    .line 205
    invoke-interface {p1, v1, v0, v3, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 206
    .line 207
    .line 208
    move-result-object p1

    .line 209
    check-cast p1, Lxhd;

    .line 210
    .line 211
    iget-object v0, p0, Lsxo;->e:Ljava/lang/String;

    .line 212
    .line 213
    const-string v1, "Forgetting %s [SD]"

    .line 214
    .line 215
    invoke-interface {p1, v1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 216
    .line 217
    .line 218
    goto :goto_2

    .line 219
    :cond_5
    sget-object p1, Lsxq;->a:Lxhg;

    .line 220
    .line 221
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 222
    .line 223
    .line 224
    move-result-object p1

    .line 225
    const/16 v3, 0x36

    .line 226
    .line 227
    invoke-interface {p1, v1, v0, v3, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 228
    .line 229
    .line 230
    move-result-object p1

    .line 231
    check-cast p1, Lxhd;

    .line 232
    .line 233
    iget-object v0, p0, Lsxo;->e:Ljava/lang/String;

    .line 234
    .line 235
    const-string v1, "Not forgetting %s. Likely it was already forgotten [SD]"

    .line 236
    .line 237
    invoke-interface {p1, v1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 238
    .line 239
    .line 240
    :goto_2
    iget-object p0, p0, Lsxo;->g:Lszd;

    .line 241
    .line 242
    invoke-virtual {p0}, Lszd;->close()V

    .line 243
    .line 244
    .line 245
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 246
    .line 247
    :cond_6
    return-object v1
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "Interaction#"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-wide v1, p0, Lsxo;->k:J

    .line 9
    .line 10
    invoke-virtual {v0, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method
