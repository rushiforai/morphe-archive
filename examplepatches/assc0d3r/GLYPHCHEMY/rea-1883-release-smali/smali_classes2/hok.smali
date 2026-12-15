.class public final synthetic Lhok;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;II)V
    .locals 0

    .line 1
    iput p3, p0, Lhok;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhok;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput p2, p0, Lhok;->a:I

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 4

    .line 1
    iget v0, p0, Lhok;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lhok;->b:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast v0, Lacef;

    .line 9
    .line 10
    iget-object v0, v0, Lacef;->b:Lacec;

    .line 11
    .line 12
    iget p0, p0, Lhok;->a:I

    .line 13
    .line 14
    invoke-virtual {v0, p0}, Lacec;->a(I)Lacdg;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0

    .line 19
    :pswitch_0
    iget-object v0, p0, Lhok;->b:Ljava/lang/Object;

    .line 20
    .line 21
    move-object v1, v0

    .line 22
    check-cast v1, Lqro;

    .line 23
    .line 24
    iget-object v2, v1, Lqro;->f:Lqrz;

    .line 25
    .line 26
    iget p0, p0, Lhok;->a:I

    .line 27
    .line 28
    iget-boolean v2, v2, Lqrz;->b:Z

    .line 29
    .line 30
    if-nez v2, :cond_0

    .line 31
    .line 32
    invoke-virtual {v1, p0}, Lqro;->e(I)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    return-object p0

    .line 37
    :cond_0
    iget-object v1, v1, Lqro;->e:Ljava/util/Map;

    .line 38
    .line 39
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    new-instance v2, Lmon;

    .line 44
    .line 45
    const/16 v3, 0x12

    .line 46
    .line 47
    invoke-direct {v2, v0, v3}, Lmon;-><init>(Ljava/lang/Object;I)V

    .line 48
    .line 49
    .line 50
    invoke-static {v1, p0, v2}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    return-object p0

    .line 55
    :pswitch_1
    sget-object v0, Lpfp;->a:Lxhg;

    .line 56
    .line 57
    iget v0, p0, Lhok;->a:I

    .line 58
    .line 59
    sget-object v1, Lpfu;->a:Lxhg;

    .line 60
    .line 61
    const-string v1, "InputConnectionUtil.getCursorCapsMode"

    .line 62
    .line 63
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    iget-object p0, p0, Lhok;->b:Ljava/lang/Object;

    .line 67
    .line 68
    :try_start_0
    sget-object v1, Lpfu;->b:Locc;

    .line 69
    .line 70
    const-string v2, "getCursorCapsMode(%d)"

    .line 71
    .line 72
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 73
    .line 74
    .line 75
    move-result-object v3

    .line 76
    invoke-virtual {v1, v2, v3}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    invoke-interface {p0, v0}, Landroid/view/inputmethod/InputConnection;->getCursorCapsMode(I)I

    .line 80
    .line 81
    .line 82
    move-result p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 83
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 84
    .line 85
    .line 86
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    goto :goto_0

    .line 91
    :catchall_0
    move-exception p0

    .line 92
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 93
    .line 94
    .line 95
    throw p0

    .line 96
    :pswitch_2
    sget-object v0, Lpfp;->a:Lxhg;

    .line 97
    .line 98
    iget v0, p0, Lhok;->a:I

    .line 99
    .line 100
    iget-object p0, p0, Lhok;->b:Ljava/lang/Object;

    .line 101
    .line 102
    invoke-static {p0, v0}, Lpfu;->b(Landroid/view/inputmethod/InputConnection;I)Ljava/lang/CharSequence;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    goto :goto_0

    .line 107
    :pswitch_3
    sget-object v0, Lpfp;->a:Lxhg;

    .line 108
    .line 109
    iget v0, p0, Lhok;->a:I

    .line 110
    .line 111
    sget-object v1, Lpfu;->a:Lxhg;

    .line 112
    .line 113
    const-string v1, "InputConnectionUtil.requestCursorUpdates"

    .line 114
    .line 115
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    iget-object p0, p0, Lhok;->b:Ljava/lang/Object;

    .line 119
    .line 120
    :try_start_1
    sget-object v1, Lpfu;->b:Locc;

    .line 121
    .line 122
    const-string v2, "requestCursorUpdates(%d)"

    .line 123
    .line 124
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 125
    .line 126
    .line 127
    move-result-object v3

    .line 128
    invoke-virtual {v1, v2, v3}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 129
    .line 130
    .line 131
    invoke-interface {p0, v0}, Landroid/view/inputmethod/InputConnection;->requestCursorUpdates(I)Z

    .line 132
    .line 133
    .line 134
    move-result p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 135
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 136
    .line 137
    .line 138
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    goto :goto_0

    .line 143
    :catchall_1
    move-exception p0

    .line 144
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 145
    .line 146
    .line 147
    throw p0

    .line 148
    :pswitch_4
    iget v0, p0, Lhok;->a:I

    .line 149
    .line 150
    iget-object p0, p0, Lhok;->b:Ljava/lang/Object;

    .line 151
    .line 152
    check-cast p0, Lpaq;

    .line 153
    .line 154
    iget-object p0, p0, Lpaq;->a:Lpac;

    .line 155
    .line 156
    invoke-interface {p0, v0}, Lpac;->gv(I)Ljava/lang/CharSequence;

    .line 157
    .line 158
    .line 159
    move-result-object p0

    .line 160
    goto :goto_0

    .line 161
    :pswitch_5
    iget-object v0, p0, Lhok;->b:Ljava/lang/Object;

    .line 162
    .line 163
    check-cast v0, Lcom/airbnb/lottie/LottieAnimationView;

    .line 164
    .line 165
    iget-boolean v1, v0, Lcom/airbnb/lottie/LottieAnimationView;->d:Z

    .line 166
    .line 167
    iget p0, p0, Lhok;->a:I

    .line 168
    .line 169
    invoke-virtual {v0}, Lcom/airbnb/lottie/LottieAnimationView;->getContext()Landroid/content/Context;

    .line 170
    .line 171
    .line 172
    move-result-object v0

    .line 173
    if-eqz v1, :cond_1

    .line 174
    .line 175
    invoke-static {v0, p0}, Ldeg;->b(Landroid/content/Context;I)Ldet;

    .line 176
    .line 177
    .line 178
    move-result-object p0

    .line 179
    goto :goto_0

    .line 180
    :cond_1
    const/4 v1, 0x0

    .line 181
    invoke-static {v0, p0, v1}, Ldeg;->c(Landroid/content/Context;ILjava/lang/String;)Ldet;

    .line 182
    .line 183
    .line 184
    move-result-object p0

    .line 185
    goto :goto_0

    .line 186
    :pswitch_6
    iget v0, p0, Lhok;->a:I

    .line 187
    .line 188
    iget-object p0, p0, Lhok;->b:Ljava/lang/Object;

    .line 189
    .line 190
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/HorizontalCompressionTextView;

    .line 191
    .line 192
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/HorizontalCompressionTextView;->b(I)F

    .line 193
    .line 194
    .line 195
    move-result p0

    .line 196
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 197
    .line 198
    .line 199
    move-result-object p0

    .line 200
    :goto_0
    return-object p0

    .line 201
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
