.class public final Lcom/google/android/keyboard/client/delight5/JniUtil;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final logger:Lxin;

.field private static volatile nativeLibraryLoaded:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "Delight5"

    .line 2
    .line 3
    invoke-static {v0}, Lxin;->i(Ljava/lang/String;)Lxin;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/keyboard/client/delight5/JniUtil;->logger:Lxin;

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    sput-boolean v0, Lcom/google/android/keyboard/client/delight5/JniUtil;->nativeLibraryLoaded:Z

    .line 11
    .line 12
    return-void
.end method

.method private constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method private static native init([BZZ)I
.end method

.method public static loadLibrary(Ljava/lang/String;)V
    .locals 8

    .line 1
    sget-object v0, Lcom/google/android/keyboard/client/delight5/JniUtil;->logger:Lxin;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxij;

    .line 8
    .line 9
    const-string v2, "com/google/android/keyboard/client/delight5/JniUtil"

    .line 10
    .line 11
    const-string v3, "loadLibrary"

    .line 12
    .line 13
    const-string v4, "JniUtil.java"

    .line 14
    .line 15
    const/16 v5, 0x20

    .line 16
    .line 17
    invoke-interface {v1, v2, v3, v5, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxij;

    .line 22
    .line 23
    sget-boolean v2, Lcom/google/android/keyboard/client/delight5/JniUtil;->nativeLibraryLoaded:Z

    .line 24
    .line 25
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    const-string v3, "loadLibrary(): nativeLibraryLoaded=%b"

    .line 30
    .line 31
    invoke-interface {v1, v3, v2}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    sget-boolean v1, Lcom/google/android/keyboard/client/delight5/JniUtil;->nativeLibraryLoaded:Z

    .line 35
    .line 36
    if-nez v1, :cond_3

    .line 37
    .line 38
    const-class v1, Lcom/google/android/keyboard/client/delight5/JniUtil;

    .line 39
    .line 40
    monitor-enter v1

    .line 41
    :try_start_0
    sget-boolean v2, Lcom/google/android/keyboard/client/delight5/JniUtil;->nativeLibraryLoaded:Z

    .line 42
    .line 43
    if-eqz v2, :cond_0

    .line 44
    .line 45
    monitor-exit v1

    .line 46
    goto :goto_1

    .line 47
    :cond_0
    const-string v2, "jni_delight5decoder"

    .line 48
    .line 49
    const/4 v3, 0x0

    .line 50
    invoke-static {v2, v3}, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->c(Ljava/lang/String;Z)Z

    .line 51
    .line 52
    .line 53
    move-result v2

    .line 54
    if-nez v2, :cond_1

    .line 55
    .line 56
    monitor-exit v1

    .line 57
    goto :goto_1

    .line 58
    :cond_1
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object v2

    .line 62
    check-cast v2, Lxij;

    .line 63
    .line 64
    const-string v5, "com/google/android/keyboard/client/delight5/JniUtil"

    .line 65
    .line 66
    const-string v6, "loadLibrary"

    .line 67
    .line 68
    const/16 v7, 0x2c

    .line 69
    .line 70
    invoke-interface {v2, v5, v6, v7, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    check-cast v2, Lxij;

    .line 75
    .line 76
    const-string v5, "Loaded jni_delight5decoder: enablePerfettoNativeTracing=%s, enableLifecycleManagement=%s"

    .line 77
    .line 78
    const/4 v6, 0x1

    .line 79
    invoke-interface {v2, v5, v6, v3}, Lxij;->N(Ljava/lang/String;ZZ)V

    .line 80
    .line 81
    .line 82
    sget-object v2, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 83
    .line 84
    invoke-virtual {p0, v2}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    invoke-static {v2, v6, v3}, Lcom/google/android/keyboard/client/delight5/JniUtil;->init([BZZ)I

    .line 89
    .line 90
    .line 91
    move-result v2

    .line 92
    if-nez v2, :cond_2

    .line 93
    .line 94
    sget-object v2, Lood;->a:Lood;

    .line 95
    .line 96
    invoke-virtual {v0, v2}, Lxin;->h(Ljava/util/logging/Level;)Lxij;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    const-string v2, "com/google/android/keyboard/client/delight5/JniUtil"

    .line 101
    .line 102
    const-string v3, "loadLibrary"

    .line 103
    .line 104
    const/16 v5, 0x35

    .line 105
    .line 106
    invoke-interface {v0, v2, v3, v5, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    check-cast v0, Lxij;

    .line 111
    .line 112
    const-string v2, "Failed to init native crash dir: %s"

    .line 113
    .line 114
    invoke-interface {v0, v2, p0}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 115
    .line 116
    .line 117
    goto :goto_0

    .line 118
    :cond_2
    sput-boolean v6, Lcom/google/android/keyboard/client/delight5/JniUtil;->nativeLibraryLoaded:Z

    .line 119
    .line 120
    :goto_0
    monitor-exit v1

    .line 121
    :cond_3
    :goto_1
    return-void

    .line 122
    :goto_2
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 123
    throw p0

    .line 124
    :catchall_0
    move-exception p0

    .line 125
    goto :goto_2
.end method
