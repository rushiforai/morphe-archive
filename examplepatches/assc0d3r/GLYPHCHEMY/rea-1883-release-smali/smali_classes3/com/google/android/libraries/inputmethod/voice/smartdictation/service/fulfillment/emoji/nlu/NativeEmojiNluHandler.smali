.class public final Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/emoji/nlu/NativeEmojiNluHandler;
.super Lzwb;
.source "PG"

# interfaces
.implements Lstv;


# static fields
.field public static final synthetic a:I

.field private static final f:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/emoji/nlu/NativeEmojiNluHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/emoji/nlu/NativeEmojiNluHandler;->f:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(J)V
    .locals 1

    .line 1
    const-string v0, "dictation_jni"

    .line 2
    .line 3
    invoke-direct {p0, p1, p2, v0}, Lzwb;-><init>(JLjava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public static native initJni([B)J
.end method

.method private native nativeRunNlu(J[B)[B
.end method


# virtual methods
.method public final declared-synchronized a(Letl;)Letm;
    .locals 7

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string v5, "NativeEmojiNluHandler.java"

    .line 3
    .line 4
    iget-boolean v0, p0, Lzwb;->e:Z

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    sget-object p1, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/emoji/nlu/NativeEmojiNluHandler;->f:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    check-cast p1, Lxhd;

    .line 15
    .line 16
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/emoji/nlu/NativeEmojiNluHandler"

    .line 17
    .line 18
    const-string v1, "runNlu"

    .line 19
    .line 20
    const/16 v2, 0x33

    .line 21
    .line 22
    invoke-interface {p1, v0, v1, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    check-cast p1, Lxhd;

    .line 27
    .line 28
    const-string v0, "runNlu() called on a closed NativeEmojiNluHandler. [SD]"

    .line 29
    .line 30
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    sget-object p1, Letm;->a:Letm;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    .line 34
    .line 35
    monitor-exit p0

    .line 36
    goto :goto_1

    .line 37
    :cond_0
    :try_start_1
    new-instance v1, Lrxm;

    .line 38
    .line 39
    const-string v0, "SD.NativeEmojiNluHandler.RunNlu"

    .line 40
    .line 41
    invoke-direct {v1, v0}, Lrxm;-><init>(Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_4

    .line 42
    .line 43
    .line 44
    :try_start_2
    iget-wide v2, p0, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/emoji/nlu/NativeEmojiNluHandler;->b:J

    .line 45
    .line 46
    invoke-virtual {p1}, Laavp;->j()[B

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    invoke-direct {p0, v2, v3, p1}, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/emoji/nlu/NativeEmojiNluHandler;->nativeRunNlu(J[B)[B

    .line 51
    .line 52
    .line 53
    move-result-object p1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 54
    :try_start_3
    invoke-virtual {v1}, Lrxm;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_4

    .line 55
    .line 56
    .line 57
    :try_start_4
    const-string v0, "SD.NativeEmojiNluHandler.ParseOutput"

    .line 58
    .line 59
    new-instance v1, Lrxm;

    .line 60
    .line 61
    invoke-direct {v1, v0}, Lrxm;-><init>(Ljava/lang/String;)V
    :try_end_4
    .catch Laaya; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 62
    .line 63
    .line 64
    :try_start_5
    invoke-static {}, Laawt;->a()Laawt;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    sget-object v2, Letm;->a:Letm;

    .line 69
    .line 70
    invoke-static {v2, p1, v0}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    check-cast p1, Letm;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 75
    .line 76
    :try_start_6
    invoke-virtual {v1}, Lrxm;->close()V
    :try_end_6
    .catch Laaya; {:try_start_6 .. :try_end_6} :catch_0
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 77
    .line 78
    .line 79
    monitor-exit p0

    .line 80
    goto :goto_1

    .line 81
    :catchall_0
    move-exception v0

    .line 82
    move-object p1, v0

    .line 83
    :try_start_7
    invoke-virtual {v1}, Lrxm;->close()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 84
    .line 85
    .line 86
    goto :goto_0

    .line 87
    :catchall_1
    move-exception v0

    .line 88
    :try_start_8
    invoke-virtual {p1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 89
    .line 90
    .line 91
    :goto_0
    throw p1
    :try_end_8
    .catch Laaya; {:try_start_8 .. :try_end_8} :catch_0
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 92
    :catch_0
    move-exception v0

    .line 93
    move-object p1, v0

    .line 94
    move-object v6, p1

    .line 95
    :try_start_9
    sget-object p1, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/emoji/nlu/NativeEmojiNluHandler;->f:Lxhg;

    .line 96
    .line 97
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    const-string v1, "Fail to parse EmojiNluResponse from byte[] returned by native method [SD]"

    .line 102
    .line 103
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/emoji/nlu/NativeEmojiNluHandler"

    .line 104
    .line 105
    const-string v3, "runNlu"

    .line 106
    .line 107
    const/16 v4, 0x3d

    .line 108
    .line 109
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 110
    .line 111
    .line 112
    sget-object p1, Letm;->a:Letm;
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    .line 113
    .line 114
    monitor-exit p0

    .line 115
    :goto_1
    return-object p1

    .line 116
    :catchall_2
    move-exception v0

    .line 117
    move-object p1, v0

    .line 118
    :try_start_a
    invoke-virtual {v1}, Lrxm;->close()V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    .line 119
    .line 120
    .line 121
    goto :goto_2

    .line 122
    :catchall_3
    move-exception v0

    .line 123
    :try_start_b
    invoke-virtual {p1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 124
    .line 125
    .line 126
    :goto_2
    throw p1

    .line 127
    :goto_3
    monitor-exit p0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_4

    .line 128
    throw p1

    .line 129
    :catchall_4
    move-exception v0

    .line 130
    move-object p1, v0

    .line 131
    goto :goto_3
.end method

.method protected native deinitJni(J)V
.end method
