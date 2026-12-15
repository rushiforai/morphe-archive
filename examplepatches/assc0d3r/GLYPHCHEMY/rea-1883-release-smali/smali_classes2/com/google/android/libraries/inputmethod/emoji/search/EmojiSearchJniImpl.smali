.class public final Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loib;


# static fields
.field public static final a:Lxhg;

.field public static volatile b:Z

.field public static final c:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

.field public static final d:Ljava/util/HashMap;

.field public static final e:Ljava/util/Set;

.field public static final f:Ljava/util/Map;

.field private static volatile h:Z


# instance fields
.field public g:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 10
    .line 11
    invoke-direct {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;-><init>()V

    .line 12
    .line 13
    .line 14
    sput-object v0, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->c:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 15
    .line 16
    new-instance v0, Ljava/util/HashMap;

    .line 17
    .line 18
    const/4 v1, 0x1

    .line 19
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(I)V

    .line 20
    .line 21
    .line 22
    sput-object v0, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->d:Ljava/util/HashMap;

    .line 23
    .line 24
    new-instance v0, Ljava/util/HashSet;

    .line 25
    .line 26
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 27
    .line 28
    .line 29
    sput-object v0, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->e:Ljava/util/Set;

    .line 30
    .line 31
    new-instance v0, Ljava/util/HashMap;

    .line 32
    .line 33
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 34
    .line 35
    .line 36
    sput-object v0, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->f:Ljava/util/Map;

    .line 37
    .line 38
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static a()V
    .locals 2

    .line 1
    sget-object v0, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->d:Ljava/util/HashMap;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-virtual {v0}, Ljava/util/HashMap;->clear()V

    .line 5
    .line 6
    .line 7
    monitor-exit v0

    .line 8
    return-void

    .line 9
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 10
    throw v1

    .line 11
    :catchall_0
    move-exception v1

    .line 12
    goto :goto_0
.end method

.method public static b()V
    .locals 6

    .line 1
    const-string v0, "EmojiSearchJniImpl.java"

    .line 2
    .line 3
    sget-boolean v1, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->b:Z

    .line 4
    .line 5
    if-nez v1, :cond_1

    .line 6
    .line 7
    sget-boolean v1, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->h:Z

    .line 8
    .line 9
    if-nez v1, :cond_1

    .line 10
    .line 11
    const-class v1, Loib;

    .line 12
    .line 13
    monitor-enter v1

    .line 14
    :try_start_0
    sget-boolean v2, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->b:Z

    .line 15
    .line 16
    if-nez v2, :cond_0

    .line 17
    .line 18
    sget-boolean v2, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->h:Z

    .line 19
    .line 20
    if-nez v2, :cond_0

    .line 21
    .line 22
    const/4 v2, 0x1

    .line 23
    sput-boolean v2, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->h:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    .line 25
    :try_start_1
    const-string v3, "emoji"

    .line 26
    .line 27
    const/4 v4, 0x0

    .line 28
    invoke-static {v3, v4}, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->c(Ljava/lang/String;Z)Z

    .line 29
    .line 30
    .line 31
    invoke-static {}, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->nativeInit()V

    .line 32
    .line 33
    .line 34
    sput-boolean v2, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->b:Z
    :try_end_1
    .catch Ljava/lang/UnsatisfiedLinkError; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 35
    .line 36
    goto :goto_1

    .line 37
    :catch_0
    move-exception v2

    .line 38
    goto :goto_0

    .line 39
    :catch_1
    move-exception v2

    .line 40
    :goto_0
    :try_start_2
    sget-object v3, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->a:Lxhg;

    .line 41
    .line 42
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    check-cast v3, Lxhd;

    .line 47
    .line 48
    invoke-interface {v3, v2}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object v2

    .line 52
    check-cast v2, Lxhd;

    .line 53
    .line 54
    const-string v3, "com/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl"

    .line 55
    .line 56
    const-string v4, "maybeLoadLibrary"

    .line 57
    .line 58
    const/16 v5, 0xb6

    .line 59
    .line 60
    invoke-interface {v2, v3, v4, v5, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    check-cast v0, Lxhd;

    .line 65
    .line 66
    const-string v2, "Failed to load emoji search native library."

    .line 67
    .line 68
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    :goto_1
    monitor-exit v1

    .line 72
    goto :goto_3

    .line 73
    :cond_0
    monitor-exit v1

    .line 74
    goto :goto_3

    .line 75
    :goto_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 76
    throw v0

    .line 77
    :catchall_0
    move-exception v0

    .line 78
    goto :goto_2

    .line 79
    :cond_1
    :goto_3
    return-void
.end method

.method private static native nativeInit()V
.end method

.method public static native nativeLoadData([Ljava/lang/String;)V
.end method

.method public static native nativeSearch([B)[B
.end method

.method public static native nativeUnloadData()V
.end method
