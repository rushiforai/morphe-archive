.class public final synthetic Lkuk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsmb;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lkuk;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkuk;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lsmc;)V
    .locals 7

    .line 1
    iget v0, p0, Lkuk;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const-string v2, "onSilenceDetected"

    .line 5
    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    sget-object v0, Lfkk;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v3

    .line 14
    check-cast v3, Lxhd;

    .line 15
    .line 16
    const/16 v4, 0x205

    .line 17
    .line 18
    const-string v5, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteRecognizer"

    .line 19
    .line 20
    const-string v6, "JetsonLiteRecognizer.java"

    .line 21
    .line 22
    invoke-interface {v3, v5, v2, v4, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    check-cast v3, Lxhd;

    .line 27
    .line 28
    const-string v4, "AudioSilenceMonitor detected silence in JetsonLiteRecognizer: %s [Lite]"

    .line 29
    .line 30
    invoke-interface {v3, v4, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    iget-object p0, p0, Lkuk;->a:Ljava/lang/Object;

    .line 34
    .line 35
    sget-object v3, Lsmc;->a:Lsmc;

    .line 36
    .line 37
    if-ne p1, v3, :cond_0

    .line 38
    .line 39
    check-cast p0, Lfkk;

    .line 40
    .line 41
    iget-object p1, p0, Lfkk;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 42
    .line 43
    invoke-virtual {p1, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 44
    .line 45
    .line 46
    iget-object p1, p0, Lfkk;->j:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 47
    .line 48
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 49
    .line 50
    .line 51
    move-result p1

    .line 52
    if-eqz p1, :cond_5

    .line 53
    .line 54
    invoke-virtual {p0}, Lfkk;->e()V

    .line 55
    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_0
    check-cast p0, Lfkk;

    .line 59
    .line 60
    iget-object p1, p0, Lfkk;->e:Lktf;

    .line 61
    .line 62
    if-eqz p1, :cond_1

    .line 63
    .line 64
    iget-object p0, p0, Lfkk;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 65
    .line 66
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 67
    .line 68
    .line 69
    move-result p0

    .line 70
    if-eqz p0, :cond_1

    .line 71
    .line 72
    sget-object p0, Lsna;->m:Lsna;

    .line 73
    .line 74
    invoke-interface {p1, p0}, Lktf;->i(Lsna;)V

    .line 75
    .line 76
    .line 77
    goto :goto_0

    .line 78
    :cond_1
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    check-cast p0, Lxhd;

    .line 83
    .line 84
    const/16 p1, 0x212

    .line 85
    .line 86
    invoke-interface {p0, v5, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    check-cast p0, Lxhd;

    .line 91
    .line 92
    const-string p1, "Ignoring silence: recognizer is not listening [Lite]"

    .line 93
    .line 94
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_2
    sget-object v0, Lkun;->a:Lxhg;

    .line 99
    .line 100
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 101
    .line 102
    .line 103
    move-result-object v3

    .line 104
    check-cast v3, Lxhd;

    .line 105
    .line 106
    const/16 v4, 0x136

    .line 107
    .line 108
    const-string v5, "com/google/android/apps/inputmethod/libs/voiceime/news3/NewS3Recognizer"

    .line 109
    .line 110
    const-string v6, "NewS3Recognizer.java"

    .line 111
    .line 112
    invoke-interface {v3, v5, v2, v4, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 113
    .line 114
    .line 115
    move-result-object v3

    .line 116
    check-cast v3, Lxhd;

    .line 117
    .line 118
    const-string v4, "AudioSilenceMonitor detected silence in NewS3Recognizer: %s [news3]"

    .line 119
    .line 120
    invoke-interface {v3, v4, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 121
    .line 122
    .line 123
    iget-object p0, p0, Lkuk;->a:Ljava/lang/Object;

    .line 124
    .line 125
    sget-object v3, Lsmc;->a:Lsmc;

    .line 126
    .line 127
    if-ne p1, v3, :cond_3

    .line 128
    .line 129
    check-cast p0, Lkun;

    .line 130
    .line 131
    iget-object p1, p0, Lkun;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 132
    .line 133
    invoke-virtual {p1, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 134
    .line 135
    .line 136
    iget-object p1, p0, Lkun;->j:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 137
    .line 138
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 139
    .line 140
    .line 141
    move-result p1

    .line 142
    if-eqz p1, :cond_5

    .line 143
    .line 144
    invoke-virtual {p0}, Lkun;->d()V

    .line 145
    .line 146
    .line 147
    goto :goto_0

    .line 148
    :cond_3
    check-cast p0, Lkun;

    .line 149
    .line 150
    iget-object p1, p0, Lkun;->d:Lktf;

    .line 151
    .line 152
    if-eqz p1, :cond_4

    .line 153
    .line 154
    iget-boolean p0, p0, Lkun;->h:Z

    .line 155
    .line 156
    if-eqz p0, :cond_4

    .line 157
    .line 158
    sget-object p0, Lsna;->m:Lsna;

    .line 159
    .line 160
    invoke-interface {p1, p0}, Lktf;->i(Lsna;)V

    .line 161
    .line 162
    .line 163
    goto :goto_0

    .line 164
    :cond_4
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    check-cast p0, Lxhd;

    .line 169
    .line 170
    const/16 p1, 0x142

    .line 171
    .line 172
    invoke-interface {p0, v5, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 173
    .line 174
    .line 175
    move-result-object p0

    .line 176
    check-cast p0, Lxhd;

    .line 177
    .line 178
    const-string p1, "Ignoring silence: recognizer is not listening [news3]"

    .line 179
    .line 180
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    :cond_5
    :goto_0
    return-void
.end method
