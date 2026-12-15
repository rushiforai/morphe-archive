.class public final Llsb;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static a:Ljava/lang/Boolean; = null

.field public static final b:Llsa;

.field public static final c:Llsa;

.field public static final d:Llsa;

.field private static f:Ljava/lang/Boolean; = null

.field private static g:Ljava/lang/String; = null

.field private static h:Z = false

.field private static i:I = -0x1

.field private static j:Ljava/lang/Boolean;

.field private static final k:Ljava/lang/ThreadLocal;

.field private static final l:Ljava/lang/ThreadLocal;

.field private static final m:Llry;

.field private static n:Llsc;

.field private static o:Llsd;


# instance fields
.field public final e:Landroid/content/Context;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/ThreadLocal;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/ThreadLocal;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Llsb;->k:Ljava/lang/ThreadLocal;

    .line 7
    .line 8
    new-instance v0, Llrt;

    .line 9
    .line 10
    invoke-direct {v0}, Ljava/lang/ThreadLocal;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v0, Llsb;->l:Ljava/lang/ThreadLocal;

    .line 14
    .line 15
    new-instance v0, Llru;

    .line 16
    .line 17
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 18
    .line 19
    .line 20
    sput-object v0, Llsb;->m:Llry;

    .line 21
    .line 22
    new-instance v0, Llrv;

    .line 23
    .line 24
    const/4 v1, 0x1

    .line 25
    invoke-direct {v0, v1}, Llrv;-><init>(I)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Llsb;->b:Llsa;

    .line 29
    .line 30
    new-instance v0, Llrv;

    .line 31
    .line 32
    const/4 v1, 0x0

    .line 33
    invoke-direct {v0, v1}, Llrv;-><init>(I)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Llsb;->c:Llsa;

    .line 37
    .line 38
    new-instance v0, Llrv;

    .line 39
    .line 40
    const/4 v1, 0x2

    .line 41
    invoke-direct {v0, v1}, Llrv;-><init>(I)V

    .line 42
    .line 43
    .line 44
    sput-object v0, Llsb;->d:Llsa;

    .line 45
    .line 46
    return-void
.end method

.method private constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llsb;->e:Landroid/content/Context;

    .line 5
    .line 6
    return-void
.end method

.method public static a(Landroid/content/Context;Ljava/lang/String;)I
    .locals 6

    .line 1
    const-string v0, "DynamiteModule"

    .line 2
    .line 3
    const-string v1, "Module descriptor id \'"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    :try_start_0
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-virtual {p0}, Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    const-string v3, "com.google.android.gms.dynamite.descriptors."

    .line 15
    .line 16
    const-string v4, ".ModuleDescriptor"

    .line 17
    .line 18
    invoke-static {p1, v3, v4}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v3

    .line 22
    invoke-virtual {p0, v3}, Ljava/lang/ClassLoader;->loadClass(Ljava/lang/String;)Ljava/lang/Class;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    const-string v3, "MODULE_ID"

    .line 27
    .line 28
    invoke-virtual {p0, v3}, Ljava/lang/Class;->getDeclaredField(Ljava/lang/String;)Ljava/lang/reflect/Field;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    const-string v4, "MODULE_VERSION"

    .line 33
    .line 34
    invoke-virtual {p0, v4}, Ljava/lang/Class;->getDeclaredField(Ljava/lang/String;)Ljava/lang/reflect/Field;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    const/4 v4, 0x0

    .line 39
    invoke-virtual {v3, v4}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v5

    .line 43
    invoke-static {v5, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    move-result v5

    .line 47
    if-nez v5, :cond_0

    .line 48
    .line 49
    invoke-virtual {v3, v4}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    new-instance v3, Ljava/lang/StringBuilder;

    .line 58
    .line 59
    invoke-direct {v3, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 63
    .line 64
    .line 65
    const-string p0, "\' didn\'t match expected id \'"

    .line 66
    .line 67
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 68
    .line 69
    .line 70
    invoke-virtual {v3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 71
    .line 72
    .line 73
    const/16 p0, 0x27

    .line 74
    .line 75
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 76
    .line 77
    .line 78
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    invoke-static {v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 83
    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_0
    invoke-virtual {p0, v4}, Ljava/lang/reflect/Field;->getInt(Ljava/lang/Object;)I

    .line 87
    .line 88
    .line 89
    move-result v2
    :try_end_0
    .catch Ljava/lang/ClassNotFoundException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 90
    goto :goto_0

    .line 91
    :catch_0
    move-exception p0

    .line 92
    invoke-virtual {p0}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    const-string p1, "Failed to load module descriptor class: "

    .line 101
    .line 102
    invoke-virtual {p1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    invoke-static {v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 107
    .line 108
    .line 109
    goto :goto_0

    .line 110
    :catch_1
    const-string p0, "Local module descriptor class for "

    .line 111
    .line 112
    const-string v1, " not found."

    .line 113
    .line 114
    invoke-static {p1, p0, v1}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    invoke-static {v0, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 119
    .line 120
    .line 121
    :goto_0
    return v2
.end method

.method public static b(Landroid/content/Context;Ljava/lang/String;Z)I
    .locals 9

    .line 1
    :try_start_0
    const-class v0, Llsb;

    .line 2
    .line 3
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 4
    :try_start_1
    sget-object v1, Llsb;->f:Ljava/lang/Boolean;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-nez v1, :cond_9

    .line 8
    .line 9
    :try_start_2
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-virtual {v1}, Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    const-class v3, Lcom/google/android/gms/dynamite/DynamiteModule$DynamiteLoaderClassLoader;

    .line 18
    .line 19
    invoke-virtual {v3}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    invoke-virtual {v1, v3}, Ljava/lang/ClassLoader;->loadClass(Ljava/lang/String;)Ljava/lang/Class;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    const-string v3, "sClassLoader"

    .line 28
    .line 29
    invoke-virtual {v1, v3}, Ljava/lang/Class;->getDeclaredField(Ljava/lang/String;)Ljava/lang/reflect/Field;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    invoke-virtual {v1}, Ljava/lang/reflect/Field;->getDeclaringClass()Ljava/lang/Class;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    monitor-enter v3
    :try_end_2
    .catch Ljava/lang/ClassNotFoundException; {:try_start_2 .. :try_end_2} :catch_4
    .catch Ljava/lang/IllegalAccessException; {:try_start_2 .. :try_end_2} :catch_3
    .catch Ljava/lang/NoSuchFieldException; {:try_start_2 .. :try_end_2} :catch_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 38
    const/4 v4, 0x0

    .line 39
    :try_start_3
    invoke-virtual {v1, v4}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v5

    .line 43
    check-cast v5, Ljava/lang/ClassLoader;

    .line 44
    .line 45
    invoke-static {}, Ljava/lang/ClassLoader;->getSystemClassLoader()Ljava/lang/ClassLoader;

    .line 46
    .line 47
    .line 48
    move-result-object v6

    .line 49
    if-ne v5, v6, :cond_0

    .line 50
    .line 51
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 52
    .line 53
    goto/16 :goto_2

    .line 54
    .line 55
    :cond_0
    if-eqz v5, :cond_1

    .line 56
    .line 57
    :try_start_4
    invoke-static {v5}, Llsb;->i(Ljava/lang/ClassLoader;)V
    :try_end_4
    .catch Llrx; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 58
    .line 59
    .line 60
    :catch_0
    :try_start_5
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 61
    .line 62
    goto/16 :goto_2

    .line 63
    .line 64
    :cond_1
    invoke-static {p0}, Llsb;->k(Landroid/content/Context;)Z

    .line 65
    .line 66
    .line 67
    move-result v5

    .line 68
    if-nez v5, :cond_2

    .line 69
    .line 70
    monitor-exit v3
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 71
    :try_start_6
    monitor-exit v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 72
    return v2

    .line 73
    :cond_2
    :try_start_7
    sget-boolean v5, Llsb;->h:Z

    .line 74
    .line 75
    if-nez v5, :cond_8

    .line 76
    .line 77
    sget-object v5, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 78
    .line 79
    sget-object v6, Llsb;->a:Ljava/lang/Boolean;

    .line 80
    .line 81
    invoke-virtual {v5, v6}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    .line 82
    .line 83
    .line 84
    move-result v5
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 85
    if-nez v5, :cond_8

    .line 86
    .line 87
    const/4 v5, 0x1

    .line 88
    :try_start_8
    invoke-static {p0, p1, p2, v5}, Llsb;->f(Landroid/content/Context;Ljava/lang/String;ZZ)I

    .line 89
    .line 90
    .line 91
    move-result v5

    .line 92
    sget-object v6, Llsb;->g:Ljava/lang/String;

    .line 93
    .line 94
    if-eqz v6, :cond_7

    .line 95
    .line 96
    invoke-virtual {v6}, Ljava/lang/String;->isEmpty()Z

    .line 97
    .line 98
    .line 99
    move-result v6

    .line 100
    if-nez v6, :cond_7

    .line 101
    .line 102
    invoke-static {}, Llrr;->a()Ljava/lang/ClassLoader;

    .line 103
    .line 104
    .line 105
    move-result-object v6

    .line 106
    if-nez v6, :cond_5

    .line 107
    .line 108
    sget v6, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 109
    .line 110
    const/16 v7, 0x1d

    .line 111
    .line 112
    if-lt v6, v7, :cond_4

    .line 113
    .line 114
    new-instance v6, Ldalvik/system/DelegateLastClassLoader;

    .line 115
    .line 116
    sget-object v7, Llsb;->g:Ljava/lang/String;

    .line 117
    .line 118
    if-eqz v7, :cond_3

    .line 119
    .line 120
    invoke-static {}, Ljava/lang/ClassLoader;->getSystemClassLoader()Ljava/lang/ClassLoader;

    .line 121
    .line 122
    .line 123
    move-result-object v8

    .line 124
    invoke-direct {v6, v7, v8}, Ldalvik/system/DelegateLastClassLoader;-><init>(Ljava/lang/String;Ljava/lang/ClassLoader;)V

    .line 125
    .line 126
    .line 127
    goto :goto_0

    .line 128
    :cond_3
    new-instance v5, Ljava/lang/NullPointerException;

    .line 129
    .line 130
    const-string v6, "null reference"

    .line 131
    .line 132
    invoke-direct {v5, v6}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    throw v5

    .line 136
    :cond_4
    new-instance v6, Llrs;

    .line 137
    .line 138
    sget-object v7, Llsb;->g:Ljava/lang/String;

    .line 139
    .line 140
    if-eqz v7, :cond_6

    .line 141
    .line 142
    invoke-static {}, Ljava/lang/ClassLoader;->getSystemClassLoader()Ljava/lang/ClassLoader;

    .line 143
    .line 144
    .line 145
    move-result-object v8

    .line 146
    invoke-direct {v6, v7, v8}, Ldalvik/system/PathClassLoader;-><init>(Ljava/lang/String;Ljava/lang/ClassLoader;)V

    .line 147
    .line 148
    .line 149
    :cond_5
    :goto_0
    invoke-static {v6}, Llsb;->i(Ljava/lang/ClassLoader;)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v1, v4, v6}, Ljava/lang/reflect/Field;->set(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    sget-object v6, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 156
    .line 157
    sput-object v6, Llsb;->f:Ljava/lang/Boolean;
    :try_end_8
    .catch Llrx; {:try_start_8 .. :try_end_8} :catch_1
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 158
    .line 159
    :try_start_9
    monitor-exit v3
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_0

    .line 160
    :try_start_a
    monitor-exit v0
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_1

    .line 161
    goto :goto_1

    .line 162
    :cond_6
    :try_start_b
    new-instance v5, Ljava/lang/NullPointerException;

    .line 163
    .line 164
    const-string v6, "null reference"

    .line 165
    .line 166
    invoke-direct {v5, v6}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 167
    .line 168
    .line 169
    throw v5
    :try_end_b
    .catch Llrx; {:try_start_b .. :try_end_b} :catch_1
    .catchall {:try_start_b .. :try_end_b} :catchall_0

    .line 170
    :cond_7
    :try_start_c
    monitor-exit v3
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_0

    .line 171
    :try_start_d
    monitor-exit v0
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_1

    .line 172
    :goto_1
    move v2, v5

    .line 173
    goto :goto_6

    .line 174
    :catch_1
    :try_start_e
    invoke-static {}, Ljava/lang/ClassLoader;->getSystemClassLoader()Ljava/lang/ClassLoader;

    .line 175
    .line 176
    .line 177
    move-result-object v5

    .line 178
    invoke-virtual {v1, v4, v5}, Ljava/lang/reflect/Field;->set(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 179
    .line 180
    .line 181
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 182
    .line 183
    goto :goto_2

    .line 184
    :cond_8
    invoke-static {}, Ljava/lang/ClassLoader;->getSystemClassLoader()Ljava/lang/ClassLoader;

    .line 185
    .line 186
    .line 187
    move-result-object v5

    .line 188
    invoke-virtual {v1, v4, v5}, Ljava/lang/reflect/Field;->set(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 189
    .line 190
    .line 191
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 192
    .line 193
    :goto_2
    monitor-exit v3

    .line 194
    goto :goto_5

    .line 195
    :goto_3
    monitor-exit v3
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_0

    .line 196
    :try_start_f
    throw v1
    :try_end_f
    .catch Ljava/lang/ClassNotFoundException; {:try_start_f .. :try_end_f} :catch_4
    .catch Ljava/lang/IllegalAccessException; {:try_start_f .. :try_end_f} :catch_3
    .catch Ljava/lang/NoSuchFieldException; {:try_start_f .. :try_end_f} :catch_2
    .catchall {:try_start_f .. :try_end_f} :catchall_1

    .line 197
    :catchall_0
    move-exception v1

    .line 198
    goto :goto_3

    .line 199
    :catch_2
    move-exception v1

    .line 200
    goto :goto_4

    .line 201
    :catch_3
    move-exception v1

    .line 202
    goto :goto_4

    .line 203
    :catch_4
    move-exception v1

    .line 204
    :goto_4
    :try_start_10
    const-string v3, "DynamiteModule"

    .line 205
    .line 206
    const-string v4, "Failed to load module via V2: "

    .line 207
    .line 208
    invoke-static {v1, v4}, Ldkc;->l(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 209
    .line 210
    .line 211
    move-result-object v1

    .line 212
    invoke-static {v3, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 213
    .line 214
    .line 215
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 216
    .line 217
    :goto_5
    sput-object v1, Llsb;->f:Ljava/lang/Boolean;

    .line 218
    .line 219
    :cond_9
    monitor-exit v0
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_1

    .line 220
    :try_start_11
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 221
    .line 222
    .line 223
    move-result v0
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_2

    .line 224
    if-eqz v0, :cond_a

    .line 225
    .line 226
    :try_start_12
    invoke-static {p0, p1, p2, v2}, Llsb;->f(Landroid/content/Context;Ljava/lang/String;ZZ)I

    .line 227
    .line 228
    .line 229
    move-result v2
    :try_end_12
    .catch Llrx; {:try_start_12 .. :try_end_12} :catch_5
    .catchall {:try_start_12 .. :try_end_12} :catchall_2

    .line 230
    goto :goto_6

    .line 231
    :catch_5
    move-exception p1

    .line 232
    :try_start_13
    const-string p2, "DynamiteModule"

    .line 233
    .line 234
    invoke-virtual {p1}, Llrx;->getMessage()Ljava/lang/String;

    .line 235
    .line 236
    .line 237
    move-result-object p1

    .line 238
    new-instance v0, Ljava/lang/StringBuilder;

    .line 239
    .line 240
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 241
    .line 242
    .line 243
    const-string v1, "Failed to retrieve remote module version: "

    .line 244
    .line 245
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 246
    .line 247
    .line 248
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 249
    .line 250
    .line 251
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 252
    .line 253
    .line 254
    move-result-object p1

    .line 255
    invoke-static {p2, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 256
    .line 257
    .line 258
    goto :goto_6

    .line 259
    :cond_a
    invoke-static {p0, p1, p2}, Llsb;->e(Landroid/content/Context;Ljava/lang/String;Z)I

    .line 260
    .line 261
    .line 262
    move-result v2
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_2

    .line 263
    :goto_6
    return v2

    .line 264
    :goto_7
    :try_start_14
    monitor-exit v0
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_1

    .line 265
    :try_start_15
    throw p1
    :try_end_15
    .catchall {:try_start_15 .. :try_end_15} :catchall_2

    .line 266
    :catchall_1
    move-exception p1

    .line 267
    goto :goto_7

    .line 268
    :catchall_2
    move-exception p1

    .line 269
    invoke-static {p0, p1}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 270
    .line 271
    .line 272
    throw p1
.end method

.method public static d(Landroid/content/Context;Llsa;Ljava/lang/String;)Llsb;
    .locals 21

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    move-object/from16 v3, p2

    .line 6
    .line 7
    const-string v0, "No acceptable module "

    .line 8
    .line 9
    const-string v4, "Considering local module "

    .line 10
    .line 11
    invoke-virtual {v1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object v5

    .line 15
    if-eqz v5, :cond_18

    .line 16
    .line 17
    sget-object v6, Llsb;->k:Ljava/lang/ThreadLocal;

    .line 18
    .line 19
    invoke-virtual {v6}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v7

    .line 23
    check-cast v7, Lxyt;

    .line 24
    .line 25
    new-instance v8, Lxyt;

    .line 26
    .line 27
    invoke-direct {v8}, Ljava/lang/Object;-><init>()V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v6, v8}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    sget-object v9, Llsb;->l:Ljava/lang/ThreadLocal;

    .line 34
    .line 35
    invoke-virtual {v9}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v10

    .line 39
    check-cast v10, Ljava/lang/Long;

    .line 40
    .line 41
    invoke-virtual {v10}, Ljava/lang/Long;->longValue()J

    .line 42
    .line 43
    .line 44
    move-result-wide v11

    .line 45
    :try_start_0
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 46
    .line 47
    .line 48
    move-result-wide v15

    .line 49
    invoke-static/range {v15 .. v16}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 50
    .line 51
    .line 52
    move-result-object v15

    .line 53
    invoke-virtual {v9, v15}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    sget-object v15, Llsb;->m:Llry;

    .line 57
    .line 58
    invoke-interface {v2, v1, v3, v15}, Llsa;->a(Landroid/content/Context;Ljava/lang/String;Llry;)Llrz;

    .line 59
    .line 60
    .line 61
    move-result-object v15
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_6

    .line 62
    const-wide/16 v16, 0x0

    .line 63
    .line 64
    :try_start_1
    const-string v13, "DynamiteModule"

    .line 65
    .line 66
    iget v14, v15, Llrz;->a:I
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_5

    .line 67
    .line 68
    move-wide/from16 v18, v11

    .line 69
    .line 70
    :try_start_2
    iget v11, v15, Llrz;->b:I

    .line 71
    .line 72
    new-instance v12, Ljava/lang/StringBuilder;

    .line 73
    .line 74
    invoke-direct {v12, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {v12, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 78
    .line 79
    .line 80
    const/16 v4, 0x3a

    .line 81
    .line 82
    invoke-virtual {v12, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 83
    .line 84
    .line 85
    invoke-virtual {v12, v14}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 86
    .line 87
    .line 88
    const-string v14, " and remote module "

    .line 89
    .line 90
    invoke-virtual {v12, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 91
    .line 92
    .line 93
    invoke-virtual {v12, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 94
    .line 95
    .line 96
    invoke-virtual {v12, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 97
    .line 98
    .line 99
    invoke-virtual {v12, v11}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    invoke-virtual {v12}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object v4

    .line 106
    invoke-static {v13, v4}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 107
    .line 108
    .line 109
    iget v4, v15, Llrz;->c:I

    .line 110
    .line 111
    if-eqz v4, :cond_15

    .line 112
    .line 113
    const/4 v11, -0x1

    .line 114
    if-ne v4, v11, :cond_0

    .line 115
    .line 116
    iget v12, v15, Llrz;->a:I

    .line 117
    .line 118
    if-eqz v12, :cond_15

    .line 119
    .line 120
    :cond_0
    const/4 v12, 0x1

    .line 121
    if-ne v4, v12, :cond_1

    .line 122
    .line 123
    iget v13, v15, Llrz;->b:I

    .line 124
    .line 125
    if-eqz v13, :cond_15

    .line 126
    .line 127
    :cond_1
    if-ne v4, v11, :cond_4

    .line 128
    .line 129
    invoke-static {v5, v3}, Llsb;->g(Landroid/content/Context;Ljava/lang/String;)Llsb;

    .line 130
    .line 131
    .line 132
    move-result-object v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_4

    .line 133
    cmp-long v1, v18, v16

    .line 134
    .line 135
    if-nez v1, :cond_2

    .line 136
    .line 137
    invoke-virtual {v9}, Ljava/lang/ThreadLocal;->remove()V

    .line 138
    .line 139
    .line 140
    goto :goto_0

    .line 141
    :cond_2
    invoke-virtual {v9, v10}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V

    .line 142
    .line 143
    .line 144
    :goto_0
    iget-object v1, v8, Lxyt;->a:Ljava/lang/Object;

    .line 145
    .line 146
    if-eqz v1, :cond_3

    .line 147
    .line 148
    invoke-interface {v1}, Landroid/database/Cursor;->close()V

    .line 149
    .line 150
    .line 151
    :cond_3
    invoke-virtual {v6, v7}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V

    .line 152
    .line 153
    .line 154
    return-object v0

    .line 155
    :cond_4
    if-ne v4, v12, :cond_14

    .line 156
    .line 157
    :try_start_3
    iget v4, v15, Llrz;->b:I
    :try_end_3
    .catch Llrx; {:try_start_3 .. :try_end_3} :catch_2
    .catchall {:try_start_3 .. :try_end_3} :catchall_4

    .line 158
    .line 159
    :try_start_4
    const-class v9, Llsb;

    .line 160
    .line 161
    monitor-enter v9
    :try_end_4
    .catch Landroid/os/RemoteException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Llrx; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 162
    :try_start_5
    invoke-static {v1}, Llsb;->k(Landroid/content/Context;)Z

    .line 163
    .line 164
    .line 165
    move-result v13

    .line 166
    if-eqz v13, :cond_10

    .line 167
    .line 168
    sget-object v13, Llsb;->f:Ljava/lang/Boolean;

    .line 169
    .line 170
    monitor-exit v9
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 171
    if-eqz v13, :cond_f

    .line 172
    .line 173
    :try_start_6
    invoke-virtual {v13}, Ljava/lang/Boolean;->booleanValue()Z

    .line 174
    .line 175
    .line 176
    move-result v13

    .line 177
    if-eqz v13, :cond_e

    .line 178
    .line 179
    const-string v13, "DynamiteModule"

    .line 180
    .line 181
    const-string v14, "Selected remote version of "

    .line 182
    .line 183
    const-string v12, ", version >= "

    .line 184
    .line 185
    invoke-static {v4, v3, v14, v12}, Ldkc;->i(ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 186
    .line 187
    .line 188
    move-result-object v12

    .line 189
    invoke-static {v13, v12}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 190
    .line 191
    .line 192
    monitor-enter v9
    :try_end_6
    .catch Landroid/os/RemoteException; {:try_start_6 .. :try_end_6} :catch_1
    .catch Llrx; {:try_start_6 .. :try_end_6} :catch_0
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 193
    :try_start_7
    sget-object v12, Llsb;->o:Llsd;

    .line 194
    .line 195
    monitor-exit v9
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 196
    if-eqz v12, :cond_d

    .line 197
    .line 198
    :try_start_8
    invoke-virtual {v6}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object v6

    .line 202
    check-cast v6, Lxyt;

    .line 203
    .line 204
    if-eqz v6, :cond_c

    .line 205
    .line 206
    iget-object v13, v6, Lxyt;->a:Ljava/lang/Object;

    .line 207
    .line 208
    if-eqz v13, :cond_c

    .line 209
    .line 210
    invoke-virtual {v1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 211
    .line 212
    .line 213
    move-result-object v13

    .line 214
    iget-object v6, v6, Lxyt;->a:Ljava/lang/Object;

    .line 215
    .line 216
    new-instance v14, Llro;

    .line 217
    .line 218
    const/4 v0, 0x0

    .line 219
    invoke-direct {v14, v0}, Llro;-><init>(Ljava/lang/Object;)V

    .line 220
    .line 221
    .line 222
    monitor-enter v9
    :try_end_8
    .catch Landroid/os/RemoteException; {:try_start_8 .. :try_end_8} :catch_1
    .catch Llrx; {:try_start_8 .. :try_end_8} :catch_0
    .catchall {:try_start_8 .. :try_end_8} :catchall_3

    .line 223
    :try_start_9
    sget v14, Llsb;->i:I

    .line 224
    .line 225
    const/4 v0, 0x2

    .line 226
    if-lt v14, v0, :cond_5

    .line 227
    .line 228
    const/16 v20, 0x1

    .line 229
    .line 230
    goto :goto_1

    .line 231
    :cond_5
    const/16 v20, 0x0

    .line 232
    .line 233
    :goto_1
    invoke-static/range {v20 .. v20}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 234
    .line 235
    .line 236
    move-result-object v14

    .line 237
    monitor-exit v9
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_0

    .line 238
    :try_start_a
    invoke-virtual {v14}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 239
    .line 240
    .line 241
    if-eqz v20, :cond_8

    .line 242
    .line 243
    new-instance v0, Llro;

    .line 244
    .line 245
    invoke-direct {v0, v13}, Llro;-><init>(Ljava/lang/Object;)V

    .line 246
    .line 247
    .line 248
    new-instance v9, Llro;

    .line 249
    .line 250
    invoke-direct {v9, v6}, Llro;-><init>(Ljava/lang/Object;)V

    .line 251
    .line 252
    .line 253
    invoke-virtual {v12}, Lemk;->a()Landroid/os/Parcel;

    .line 254
    .line 255
    .line 256
    move-result-object v6

    .line 257
    sget v13, Lemm;->a:I

    .line 258
    .line 259
    invoke-virtual {v6, v0}, Landroid/os/Parcel;->writeStrongBinder(Landroid/os/IBinder;)V

    .line 260
    .line 261
    .line 262
    invoke-virtual {v6, v3}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 263
    .line 264
    .line 265
    invoke-virtual {v6, v4}, Landroid/os/Parcel;->writeInt(I)V

    .line 266
    .line 267
    .line 268
    invoke-virtual {v6, v9}, Landroid/os/Parcel;->writeStrongBinder(Landroid/os/IBinder;)V

    .line 269
    .line 270
    .line 271
    const/4 v0, 0x3

    .line 272
    invoke-virtual {v12, v0, v6}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 273
    .line 274
    .line 275
    move-result-object v0

    .line 276
    invoke-virtual {v0}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 277
    .line 278
    .line 279
    move-result-object v4

    .line 280
    if-nez v4, :cond_6

    .line 281
    .line 282
    const/4 v4, 0x0

    .line 283
    goto :goto_2

    .line 284
    :cond_6
    const-string v6, "com.google.android.gms.dynamic.IObjectWrapper"

    .line 285
    .line 286
    invoke-interface {v4, v6}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 287
    .line 288
    .line 289
    move-result-object v6

    .line 290
    instance-of v9, v6, Llrp;

    .line 291
    .line 292
    if-eqz v9, :cond_7

    .line 293
    .line 294
    move-object v4, v6

    .line 295
    check-cast v4, Llrp;

    .line 296
    .line 297
    goto :goto_2

    .line 298
    :cond_7
    new-instance v6, Llrn;

    .line 299
    .line 300
    invoke-direct {v6, v4}, Llrn;-><init>(Landroid/os/IBinder;)V

    .line 301
    .line 302
    .line 303
    move-object v4, v6

    .line 304
    :goto_2
    invoke-virtual {v0}, Landroid/os/Parcel;->recycle()V

    .line 305
    .line 306
    .line 307
    goto :goto_4

    .line 308
    :cond_8
    const-string v9, "DynamiteModule"

    .line 309
    .line 310
    const-string v14, "Dynamite loader version < 2, falling back to loadModule2"

    .line 311
    .line 312
    invoke-static {v9, v14}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 313
    .line 314
    .line 315
    new-instance v9, Llro;

    .line 316
    .line 317
    invoke-direct {v9, v13}, Llro;-><init>(Ljava/lang/Object;)V

    .line 318
    .line 319
    .line 320
    new-instance v13, Llro;

    .line 321
    .line 322
    invoke-direct {v13, v6}, Llro;-><init>(Ljava/lang/Object;)V

    .line 323
    .line 324
    .line 325
    invoke-virtual {v12}, Lemk;->a()Landroid/os/Parcel;

    .line 326
    .line 327
    .line 328
    move-result-object v6

    .line 329
    invoke-static {v6, v9}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 330
    .line 331
    .line 332
    invoke-virtual {v6, v3}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 333
    .line 334
    .line 335
    invoke-virtual {v6, v4}, Landroid/os/Parcel;->writeInt(I)V

    .line 336
    .line 337
    .line 338
    invoke-static {v6, v13}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 339
    .line 340
    .line 341
    invoke-virtual {v12, v0, v6}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 342
    .line 343
    .line 344
    move-result-object v0

    .line 345
    invoke-virtual {v0}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 346
    .line 347
    .line 348
    move-result-object v4

    .line 349
    if-nez v4, :cond_9

    .line 350
    .line 351
    const/4 v4, 0x0

    .line 352
    goto :goto_3

    .line 353
    :cond_9
    const-string v6, "com.google.android.gms.dynamic.IObjectWrapper"

    .line 354
    .line 355
    invoke-interface {v4, v6}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 356
    .line 357
    .line 358
    move-result-object v6

    .line 359
    instance-of v9, v6, Llrp;

    .line 360
    .line 361
    if-eqz v9, :cond_a

    .line 362
    .line 363
    move-object v4, v6

    .line 364
    check-cast v4, Llrp;

    .line 365
    .line 366
    goto :goto_3

    .line 367
    :cond_a
    new-instance v6, Llrn;

    .line 368
    .line 369
    invoke-direct {v6, v4}, Llrn;-><init>(Landroid/os/IBinder;)V

    .line 370
    .line 371
    .line 372
    move-object v4, v6

    .line 373
    :goto_3
    invoke-virtual {v0}, Landroid/os/Parcel;->recycle()V

    .line 374
    .line 375
    .line 376
    :goto_4
    invoke-static {v4}, Llro;->b(Llrp;)Ljava/lang/Object;

    .line 377
    .line 378
    .line 379
    move-result-object v0

    .line 380
    check-cast v0, Landroid/content/Context;

    .line 381
    .line 382
    if-eqz v0, :cond_b

    .line 383
    .line 384
    new-instance v4, Llsb;

    .line 385
    .line 386
    invoke-direct {v4, v0}, Llsb;-><init>(Landroid/content/Context;)V

    .line 387
    .line 388
    .line 389
    move-object v0, v4

    .line 390
    goto/16 :goto_8

    .line 391
    .line 392
    :cond_b
    new-instance v0, Llrx;

    .line 393
    .line 394
    const-string v4, "Failed to get module context"

    .line 395
    .line 396
    invoke-direct {v0, v4}, Llrx;-><init>(Ljava/lang/String;)V

    .line 397
    .line 398
    .line 399
    throw v0
    :try_end_a
    .catch Landroid/os/RemoteException; {:try_start_a .. :try_end_a} :catch_1
    .catch Llrx; {:try_start_a .. :try_end_a} :catch_0
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    .line 400
    :goto_5
    :try_start_b
    monitor-exit v9
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_0

    .line 401
    :try_start_c
    throw v0

    .line 402
    :catchall_0
    move-exception v0

    .line 403
    goto :goto_5

    .line 404
    :cond_c
    new-instance v0, Llrx;

    .line 405
    .line 406
    const-string v4, "No result cursor"

    .line 407
    .line 408
    invoke-direct {v0, v4}, Llrx;-><init>(Ljava/lang/String;)V

    .line 409
    .line 410
    .line 411
    throw v0

    .line 412
    :cond_d
    new-instance v0, Llrx;

    .line 413
    .line 414
    const-string v4, "DynamiteLoaderV2 was not cached."

    .line 415
    .line 416
    invoke-direct {v0, v4}, Llrx;-><init>(Ljava/lang/String;)V

    .line 417
    .line 418
    .line 419
    throw v0
    :try_end_c
    .catch Landroid/os/RemoteException; {:try_start_c .. :try_end_c} :catch_1
    .catch Llrx; {:try_start_c .. :try_end_c} :catch_0
    .catchall {:try_start_c .. :try_end_c} :catchall_3

    .line 420
    :goto_6
    :try_start_d
    monitor-exit v9
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_1

    .line 421
    :try_start_e
    throw v0

    .line 422
    :catchall_1
    move-exception v0

    .line 423
    goto :goto_6

    .line 424
    :cond_e
    invoke-static {v1, v3, v4}, Llsb;->h(Landroid/content/Context;Ljava/lang/String;I)Llsb;

    .line 425
    .line 426
    .line 427
    move-result-object v0

    .line 428
    goto :goto_8

    .line 429
    :cond_f
    new-instance v0, Llrx;

    .line 430
    .line 431
    const-string v4, "Failed to determine which loading route to use."

    .line 432
    .line 433
    invoke-direct {v0, v4}, Llrx;-><init>(Ljava/lang/String;)V

    .line 434
    .line 435
    .line 436
    throw v0
    :try_end_e
    .catch Landroid/os/RemoteException; {:try_start_e .. :try_end_e} :catch_1
    .catch Llrx; {:try_start_e .. :try_end_e} :catch_0
    .catchall {:try_start_e .. :try_end_e} :catchall_3

    .line 437
    :cond_10
    :try_start_f
    new-instance v0, Llrx;

    .line 438
    .line 439
    const-string v4, "Remote loading disabled"

    .line 440
    .line 441
    invoke-direct {v0, v4}, Llrx;-><init>(Ljava/lang/String;)V

    .line 442
    .line 443
    .line 444
    throw v0

    .line 445
    :goto_7
    monitor-exit v9
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_2

    .line 446
    :try_start_10
    throw v0
    :try_end_10
    .catch Landroid/os/RemoteException; {:try_start_10 .. :try_end_10} :catch_1
    .catch Llrx; {:try_start_10 .. :try_end_10} :catch_0
    .catchall {:try_start_10 .. :try_end_10} :catchall_3

    .line 447
    :catchall_2
    move-exception v0

    .line 448
    goto :goto_7

    .line 449
    :catchall_3
    move-exception v0

    .line 450
    :try_start_11
    invoke-static {v1, v0}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 451
    .line 452
    .line 453
    new-instance v4, Llrx;

    .line 454
    .line 455
    const-string v6, "Failed to load remote module."

    .line 456
    .line 457
    invoke-direct {v4, v6, v0}, Llrx;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 458
    .line 459
    .line 460
    throw v4

    .line 461
    :catch_0
    move-exception v0

    .line 462
    throw v0

    .line 463
    :catch_1
    move-exception v0

    .line 464
    new-instance v4, Llrx;

    .line 465
    .line 466
    const-string v6, "Failed to load remote module."

    .line 467
    .line 468
    invoke-direct {v4, v6, v0}, Llrx;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 469
    .line 470
    .line 471
    throw v4
    :try_end_11
    .catch Llrx; {:try_start_11 .. :try_end_11} :catch_2
    .catchall {:try_start_11 .. :try_end_11} :catchall_4

    .line 472
    :catch_2
    move-exception v0

    .line 473
    :try_start_12
    const-string v4, "DynamiteModule"

    .line 474
    .line 475
    invoke-virtual {v0}, Llrx;->getMessage()Ljava/lang/String;

    .line 476
    .line 477
    .line 478
    move-result-object v6

    .line 479
    new-instance v9, Ljava/lang/StringBuilder;

    .line 480
    .line 481
    invoke-direct {v9}, Ljava/lang/StringBuilder;-><init>()V

    .line 482
    .line 483
    .line 484
    const-string v12, "Failed to load remote module: "

    .line 485
    .line 486
    invoke-virtual {v9, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 487
    .line 488
    .line 489
    invoke-virtual {v9, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 490
    .line 491
    .line 492
    invoke-virtual {v9}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 493
    .line 494
    .line 495
    move-result-object v6

    .line 496
    invoke-static {v4, v6}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 497
    .line 498
    .line 499
    iget v4, v15, Llrz;->a:I

    .line 500
    .line 501
    if-eqz v4, :cond_13

    .line 502
    .line 503
    new-instance v6, Llrw;

    .line 504
    .line 505
    invoke-direct {v6, v4}, Llrw;-><init>(I)V

    .line 506
    .line 507
    .line 508
    invoke-interface {v2, v1, v3, v6}, Llsa;->a(Landroid/content/Context;Ljava/lang/String;Llry;)Llrz;

    .line 509
    .line 510
    .line 511
    move-result-object v1

    .line 512
    iget v1, v1, Llrz;->c:I

    .line 513
    .line 514
    if-ne v1, v11, :cond_13

    .line 515
    .line 516
    invoke-static {v5, v3}, Llsb;->g(Landroid/content/Context;Ljava/lang/String;)Llsb;

    .line 517
    .line 518
    .line 519
    move-result-object v0
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_4

    .line 520
    :goto_8
    cmp-long v1, v18, v16

    .line 521
    .line 522
    sget-object v2, Llsb;->l:Ljava/lang/ThreadLocal;

    .line 523
    .line 524
    if-nez v1, :cond_11

    .line 525
    .line 526
    invoke-virtual {v2}, Ljava/lang/ThreadLocal;->remove()V

    .line 527
    .line 528
    .line 529
    goto :goto_9

    .line 530
    :cond_11
    invoke-virtual {v2, v10}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V

    .line 531
    .line 532
    .line 533
    :goto_9
    iget-object v1, v8, Lxyt;->a:Ljava/lang/Object;

    .line 534
    .line 535
    if-eqz v1, :cond_12

    .line 536
    .line 537
    invoke-interface {v1}, Landroid/database/Cursor;->close()V

    .line 538
    .line 539
    .line 540
    :cond_12
    sget-object v1, Llsb;->k:Ljava/lang/ThreadLocal;

    .line 541
    .line 542
    invoke-virtual {v1, v7}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V

    .line 543
    .line 544
    .line 545
    return-object v0

    .line 546
    :cond_13
    :try_start_13
    new-instance v1, Llrx;

    .line 547
    .line 548
    const-string v2, "Remote load failed. No local fallback found."

    .line 549
    .line 550
    invoke-direct {v1, v2, v0}, Llrx;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 551
    .line 552
    .line 553
    throw v1

    .line 554
    :cond_14
    new-instance v0, Llrx;

    .line 555
    .line 556
    const-string v1, "VersionPolicy returned invalid code:"

    .line 557
    .line 558
    const/4 v2, 0x0

    .line 559
    invoke-static {v2, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 560
    .line 561
    .line 562
    move-result-object v1

    .line 563
    invoke-direct {v0, v1}, Llrx;-><init>(Ljava/lang/String;)V

    .line 564
    .line 565
    .line 566
    throw v0

    .line 567
    :cond_15
    new-instance v1, Llrx;

    .line 568
    .line 569
    iget v2, v15, Llrz;->a:I

    .line 570
    .line 571
    iget v4, v15, Llrz;->b:I

    .line 572
    .line 573
    new-instance v5, Ljava/lang/StringBuilder;

    .line 574
    .line 575
    invoke-direct {v5, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 576
    .line 577
    .line 578
    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 579
    .line 580
    .line 581
    const-string v0, " found. Local version is "

    .line 582
    .line 583
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 584
    .line 585
    .line 586
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 587
    .line 588
    .line 589
    const-string v0, " and remote version is "

    .line 590
    .line 591
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 592
    .line 593
    .line 594
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 595
    .line 596
    .line 597
    const/16 v0, 0x2e

    .line 598
    .line 599
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 600
    .line 601
    .line 602
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 603
    .line 604
    .line 605
    move-result-object v0

    .line 606
    invoke-direct {v1, v0}, Llrx;-><init>(Ljava/lang/String;)V

    .line 607
    .line 608
    .line 609
    throw v1
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_4

    .line 610
    :catchall_4
    move-exception v0

    .line 611
    goto :goto_a

    .line 612
    :catchall_5
    move-exception v0

    .line 613
    move-wide/from16 v18, v11

    .line 614
    .line 615
    goto :goto_a

    .line 616
    :catchall_6
    move-exception v0

    .line 617
    move-wide/from16 v18, v11

    .line 618
    .line 619
    const-wide/16 v16, 0x0

    .line 620
    .line 621
    :goto_a
    cmp-long v1, v18, v16

    .line 622
    .line 623
    sget-object v2, Llsb;->l:Ljava/lang/ThreadLocal;

    .line 624
    .line 625
    if-nez v1, :cond_16

    .line 626
    .line 627
    invoke-virtual {v2}, Ljava/lang/ThreadLocal;->remove()V

    .line 628
    .line 629
    .line 630
    goto :goto_b

    .line 631
    :cond_16
    invoke-virtual {v2, v10}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V

    .line 632
    .line 633
    .line 634
    :goto_b
    iget-object v1, v8, Lxyt;->a:Ljava/lang/Object;

    .line 635
    .line 636
    if-eqz v1, :cond_17

    .line 637
    .line 638
    invoke-interface {v1}, Landroid/database/Cursor;->close()V

    .line 639
    .line 640
    .line 641
    :cond_17
    sget-object v1, Llsb;->k:Ljava/lang/ThreadLocal;

    .line 642
    .line 643
    invoke-virtual {v1, v7}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V

    .line 644
    .line 645
    .line 646
    throw v0

    .line 647
    :cond_18
    new-instance v0, Llrx;

    .line 648
    .line 649
    const-string v1, "null application Context"

    .line 650
    .line 651
    invoke-direct {v0, v1}, Llrx;-><init>(Ljava/lang/String;)V

    .line 652
    .line 653
    .line 654
    throw v0
.end method

.method private static e(Landroid/content/Context;Ljava/lang/String;Z)I
    .locals 8

    .line 1
    const-string v0, "DynamiteModule"

    .line 2
    .line 3
    const-string v1, "Failed to retrieve remote module version: "

    .line 4
    .line 5
    invoke-static {p0}, Llsb;->l(Landroid/content/Context;)Llsc;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    const/4 v3, 0x0

    .line 10
    if-eqz v2, :cond_9

    .line 11
    .line 12
    const/4 v4, 0x0

    .line 13
    :try_start_0
    invoke-virtual {v2}, Llsc;->e()I

    .line 14
    .line 15
    .line 16
    move-result v5

    .line 17
    const/4 v6, 0x3

    .line 18
    if-lt v5, v6, :cond_6

    .line 19
    .line 20
    sget-object v5, Llsb;->k:Ljava/lang/ThreadLocal;

    .line 21
    .line 22
    invoke-virtual {v5}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v5

    .line 26
    check-cast v5, Lxyt;

    .line 27
    .line 28
    if-eqz v5, :cond_0

    .line 29
    .line 30
    iget-object v5, v5, Lxyt;->a:Ljava/lang/Object;

    .line 31
    .line 32
    if-eqz v5, :cond_0

    .line 33
    .line 34
    invoke-interface {v5, v3}, Landroid/database/Cursor;->getInt(I)I

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    return v3

    .line 39
    :cond_0
    new-instance v5, Llro;

    .line 40
    .line 41
    invoke-direct {v5, p0}, Llro;-><init>(Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    sget-object p0, Llsb;->l:Ljava/lang/ThreadLocal;

    .line 45
    .line 46
    invoke-virtual {p0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    check-cast p0, Ljava/lang/Long;

    .line 51
    .line 52
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 53
    .line 54
    .line 55
    move-result-wide v6

    .line 56
    invoke-virtual {v2}, Lemk;->a()Landroid/os/Parcel;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    invoke-static {p0, v5}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 61
    .line 62
    .line 63
    invoke-virtual {p0, p1}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {p0, p2}, Landroid/os/Parcel;->writeInt(I)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {p0, v6, v7}, Landroid/os/Parcel;->writeLong(J)V

    .line 70
    .line 71
    .line 72
    const/4 p1, 0x7

    .line 73
    invoke-virtual {v2, p1, p0}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    invoke-virtual {p0}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 78
    .line 79
    .line 80
    move-result-object p1

    .line 81
    if-nez p1, :cond_1

    .line 82
    .line 83
    move-object p2, v4

    .line 84
    goto :goto_0

    .line 85
    :cond_1
    const-string p2, "com.google.android.gms.dynamic.IObjectWrapper"

    .line 86
    .line 87
    invoke-interface {p1, p2}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 88
    .line 89
    .line 90
    move-result-object p2

    .line 91
    instance-of v2, p2, Llrp;

    .line 92
    .line 93
    if-eqz v2, :cond_2

    .line 94
    .line 95
    check-cast p2, Llrp;

    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_2
    new-instance p2, Llrn;

    .line 99
    .line 100
    invoke-direct {p2, p1}, Llrn;-><init>(Landroid/os/IBinder;)V

    .line 101
    .line 102
    .line 103
    :goto_0
    invoke-virtual {p0}, Landroid/os/Parcel;->recycle()V

    .line 104
    .line 105
    .line 106
    invoke-static {p2}, Llro;->b(Llrp;)Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    check-cast p0, Landroid/database/Cursor;
    :try_end_0
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_5
    .catch Ljava/lang/NoClassDefFoundError; {:try_start_0 .. :try_end_0} :catch_4
    .catch Ljava/lang/VerifyError; {:try_start_0 .. :try_end_0} :catch_3
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 111
    .line 112
    if-eqz p0, :cond_5

    .line 113
    .line 114
    :try_start_1
    invoke-interface {p0}, Landroid/database/Cursor;->moveToFirst()Z

    .line 115
    .line 116
    .line 117
    move-result p1

    .line 118
    if-eqz p1, :cond_5

    .line 119
    .line 120
    invoke-interface {p0, v3}, Landroid/database/Cursor;->getInt(I)I

    .line 121
    .line 122
    .line 123
    move-result p1

    .line 124
    if-lez p1, :cond_3

    .line 125
    .line 126
    invoke-static {p0}, Llsb;->j(Landroid/database/Cursor;)Z

    .line 127
    .line 128
    .line 129
    move-result p2

    .line 130
    if-nez p2, :cond_4

    .line 131
    .line 132
    :cond_3
    move-object v4, p0

    .line 133
    :cond_4
    move v3, p1

    .line 134
    goto/16 :goto_5

    .line 135
    .line 136
    :cond_5
    const-string p1, "Failed to retrieve remote module version."

    .line 137
    .line 138
    invoke-static {v0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_1
    .catch Landroid/os/RemoteException; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/lang/NoClassDefFoundError; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/VerifyError; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 139
    .line 140
    .line 141
    move-object v4, p0

    .line 142
    goto/16 :goto_5

    .line 143
    .line 144
    :catchall_0
    move-exception p1

    .line 145
    move-object v4, p0

    .line 146
    goto/16 :goto_6

    .line 147
    .line 148
    :catch_0
    move-exception p1

    .line 149
    goto :goto_1

    .line 150
    :catch_1
    move-exception p1

    .line 151
    goto :goto_1

    .line 152
    :catch_2
    move-exception p1

    .line 153
    :goto_1
    move-object v4, p0

    .line 154
    goto :goto_4

    .line 155
    :cond_6
    const/4 v7, 0x2

    .line 156
    if-ne v5, v7, :cond_7

    .line 157
    .line 158
    :try_start_2
    const-string v5, "IDynamite loader version = 2, no high precision latency measurement."

    .line 159
    .line 160
    invoke-static {v0, v5}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 161
    .line 162
    .line 163
    new-instance v5, Llro;

    .line 164
    .line 165
    invoke-direct {v5, p0}, Llro;-><init>(Ljava/lang/Object;)V

    .line 166
    .line 167
    .line 168
    invoke-virtual {v2}, Lemk;->a()Landroid/os/Parcel;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    invoke-static {p0, v5}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 173
    .line 174
    .line 175
    invoke-virtual {p0, p1}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 176
    .line 177
    .line 178
    invoke-virtual {p0, p2}, Landroid/os/Parcel;->writeInt(I)V

    .line 179
    .line 180
    .line 181
    const/4 p1, 0x5

    .line 182
    invoke-virtual {v2, p1, p0}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 183
    .line 184
    .line 185
    move-result-object p0

    .line 186
    invoke-virtual {p0}, Landroid/os/Parcel;->readInt()I

    .line 187
    .line 188
    .line 189
    move-result p1

    .line 190
    invoke-virtual {p0}, Landroid/os/Parcel;->recycle()V

    .line 191
    .line 192
    .line 193
    goto :goto_2

    .line 194
    :cond_7
    const-string v5, "IDynamite loader version < 2, falling back to getModuleVersion2"

    .line 195
    .line 196
    invoke-static {v0, v5}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 197
    .line 198
    .line 199
    new-instance v5, Llro;

    .line 200
    .line 201
    invoke-direct {v5, p0}, Llro;-><init>(Ljava/lang/Object;)V

    .line 202
    .line 203
    .line 204
    invoke-virtual {v2}, Lemk;->a()Landroid/os/Parcel;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    invoke-static {p0, v5}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 209
    .line 210
    .line 211
    invoke-virtual {p0, p1}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 212
    .line 213
    .line 214
    invoke-virtual {p0, p2}, Landroid/os/Parcel;->writeInt(I)V

    .line 215
    .line 216
    .line 217
    invoke-virtual {v2, v6, p0}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 218
    .line 219
    .line 220
    move-result-object p0

    .line 221
    invoke-virtual {p0}, Landroid/os/Parcel;->readInt()I

    .line 222
    .line 223
    .line 224
    move-result p1

    .line 225
    invoke-virtual {p0}, Landroid/os/Parcel;->recycle()V
    :try_end_2
    .catch Landroid/os/RemoteException; {:try_start_2 .. :try_end_2} :catch_5
    .catch Ljava/lang/NoClassDefFoundError; {:try_start_2 .. :try_end_2} :catch_4
    .catch Ljava/lang/VerifyError; {:try_start_2 .. :try_end_2} :catch_3
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 226
    .line 227
    .line 228
    :goto_2
    move v3, p1

    .line 229
    goto :goto_7

    .line 230
    :catch_3
    move-exception p0

    .line 231
    goto :goto_3

    .line 232
    :catch_4
    move-exception p0

    .line 233
    goto :goto_3

    .line 234
    :catch_5
    move-exception p0

    .line 235
    :goto_3
    move-object p1, p0

    .line 236
    :goto_4
    :try_start_3
    invoke-virtual {p1}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    new-instance p1, Ljava/lang/StringBuilder;

    .line 241
    .line 242
    invoke-direct {p1, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 243
    .line 244
    .line 245
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 246
    .line 247
    .line 248
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 249
    .line 250
    .line 251
    move-result-object p0

    .line 252
    invoke-static {v0, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 253
    .line 254
    .line 255
    :goto_5
    if-eqz v4, :cond_9

    .line 256
    .line 257
    invoke-interface {v4}, Landroid/database/Cursor;->close()V

    .line 258
    .line 259
    .line 260
    goto :goto_7

    .line 261
    :catchall_1
    move-exception p0

    .line 262
    move-object p1, p0

    .line 263
    :goto_6
    if-eqz v4, :cond_8

    .line 264
    .line 265
    invoke-interface {v4}, Landroid/database/Cursor;->close()V

    .line 266
    .line 267
    .line 268
    :cond_8
    throw p1

    .line 269
    :cond_9
    :goto_7
    return v3
.end method

.method private static f(Landroid/content/Context;Ljava/lang/String;ZZ)I
    .locals 12

    .line 1
    const/4 v1, 0x0

    .line 2
    :try_start_0
    sget-object v0, Llsb;->l:Ljava/lang/ThreadLocal;

    .line 3
    .line 4
    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Ljava/lang/Long;

    .line 9
    .line 10
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 11
    .line 12
    .line 13
    move-result-wide v2

    .line 14
    const-string v0, "api_force_staging"

    .line 15
    .line 16
    const-string v4, "api"

    .line 17
    .line 18
    const/4 v5, 0x1

    .line 19
    if-eq v5, p2, :cond_0

    .line 20
    .line 21
    move-object v0, v4

    .line 22
    :cond_0
    new-instance p2, Landroid/net/Uri$Builder;

    .line 23
    .line 24
    invoke-direct {p2}, Landroid/net/Uri$Builder;-><init>()V

    .line 25
    .line 26
    .line 27
    const-string v4, "content"

    .line 28
    .line 29
    invoke-virtual {p2, v4}, Landroid/net/Uri$Builder;->scheme(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 30
    .line 31
    .line 32
    move-result-object p2

    .line 33
    const-string v4, "com.google.android.gms.chimera"

    .line 34
    .line 35
    invoke-virtual {p2, v4}, Landroid/net/Uri$Builder;->authority(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    invoke-virtual {p2, v0}, Landroid/net/Uri$Builder;->path(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 40
    .line 41
    .line 42
    move-result-object p2

    .line 43
    invoke-virtual {p2, p1}, Landroid/net/Uri$Builder;->appendPath(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    const-string p2, "requestStartUptime"

    .line 48
    .line 49
    invoke-static {v2, v3}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    invoke-virtual {p1, p2, v0}, Landroid/net/Uri$Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    invoke-virtual {p1}, Landroid/net/Uri$Builder;->build()Landroid/net/Uri;

    .line 58
    .line 59
    .line 60
    move-result-object v7

    .line 61
    invoke-virtual {p0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    invoke-virtual {p0, v7}, Landroid/content/ContentResolver;->acquireUnstableContentProviderClient(Landroid/net/Uri;)Landroid/content/ContentProviderClient;

    .line 66
    .line 67
    .line 68
    move-result-object v6
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_2
    .catchall {:try_start_0 .. :try_end_0} :catchall_6

    .line 69
    const/4 p0, 0x2

    .line 70
    const/4 p1, 0x0

    .line 71
    if-eqz v6, :cond_a

    .line 72
    .line 73
    const/4 v10, 0x0

    .line 74
    const/4 v11, 0x0

    .line 75
    const/4 v8, 0x0

    .line 76
    const/4 v9, 0x0

    .line 77
    :try_start_1
    invoke-virtual/range {v6 .. v11}, Landroid/content/ContentProviderClient;->query(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;

    .line 78
    .line 79
    .line 80
    move-result-object p2
    :try_end_1
    .catch Landroid/os/RemoteException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 81
    if-eqz p2, :cond_9

    .line 82
    .line 83
    :try_start_2
    invoke-interface {p2}, Landroid/database/Cursor;->getCount()I

    .line 84
    .line 85
    .line 86
    move-result v0

    .line 87
    invoke-interface {p2}, Landroid/database/Cursor;->getColumnCount()I

    .line 88
    .line 89
    .line 90
    move-result v2

    .line 91
    new-instance v3, Landroid/database/MatrixCursor;

    .line 92
    .line 93
    invoke-interface {p2}, Landroid/database/Cursor;->getColumnNames()[Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object v4

    .line 97
    invoke-direct {v3, v4, v0}, Landroid/database/MatrixCursor;-><init>([Ljava/lang/String;I)V

    .line 98
    .line 99
    .line 100
    move v4, p1

    .line 101
    :goto_0
    if-ge v4, v0, :cond_8

    .line 102
    .line 103
    invoke-interface {p2, v4}, Landroid/database/Cursor;->moveToPosition(I)Z

    .line 104
    .line 105
    .line 106
    move-result v7

    .line 107
    if-eqz v7, :cond_7

    .line 108
    .line 109
    new-array v7, v2, [Ljava/lang/Object;

    .line 110
    .line 111
    move v8, p1

    .line 112
    :goto_1
    if-ge v8, v2, :cond_6

    .line 113
    .line 114
    invoke-interface {p2, v8}, Landroid/database/Cursor;->getType(I)I

    .line 115
    .line 116
    .line 117
    move-result v9

    .line 118
    if-eqz v9, :cond_5

    .line 119
    .line 120
    if-eq v9, v5, :cond_4

    .line 121
    .line 122
    if-eq v9, p0, :cond_3

    .line 123
    .line 124
    const/4 v10, 0x3

    .line 125
    if-eq v9, v10, :cond_2

    .line 126
    .line 127
    const/4 v10, 0x4

    .line 128
    if-ne v9, v10, :cond_1

    .line 129
    .line 130
    invoke-interface {p2, v8}, Landroid/database/Cursor;->getBlob(I)[B

    .line 131
    .line 132
    .line 133
    move-result-object v9

    .line 134
    aput-object v9, v7, v8

    .line 135
    .line 136
    goto :goto_2

    .line 137
    :cond_1
    new-instance v0, Landroid/os/RemoteException;

    .line 138
    .line 139
    const-string v2, "Unknown column type"

    .line 140
    .line 141
    invoke-direct {v0, v2}, Landroid/os/RemoteException;-><init>(Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    throw v0

    .line 145
    :cond_2
    invoke-interface {p2, v8}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 146
    .line 147
    .line 148
    move-result-object v9

    .line 149
    aput-object v9, v7, v8

    .line 150
    .line 151
    goto :goto_2

    .line 152
    :cond_3
    invoke-interface {p2, v8}, Landroid/database/Cursor;->getDouble(I)D

    .line 153
    .line 154
    .line 155
    move-result-wide v9

    .line 156
    invoke-static {v9, v10}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 157
    .line 158
    .line 159
    move-result-object v9

    .line 160
    aput-object v9, v7, v8

    .line 161
    .line 162
    goto :goto_2

    .line 163
    :cond_4
    invoke-interface {p2, v8}, Landroid/database/Cursor;->getLong(I)J

    .line 164
    .line 165
    .line 166
    move-result-wide v9

    .line 167
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 168
    .line 169
    .line 170
    move-result-object v9

    .line 171
    aput-object v9, v7, v8

    .line 172
    .line 173
    goto :goto_2

    .line 174
    :cond_5
    aput-object v1, v7, v8

    .line 175
    .line 176
    :goto_2
    add-int/lit8 v8, v8, 0x1

    .line 177
    .line 178
    goto :goto_1

    .line 179
    :cond_6
    invoke-virtual {v3, v7}, Landroid/database/MatrixCursor;->addRow([Ljava/lang/Object;)V

    .line 180
    .line 181
    .line 182
    add-int/lit8 v4, v4, 0x1

    .line 183
    .line 184
    goto :goto_0

    .line 185
    :cond_7
    new-instance v0, Landroid/os/RemoteException;

    .line 186
    .line 187
    const-string v2, "Cursor read incomplete (ContentProvider dead?)"

    .line 188
    .line 189
    invoke-direct {v0, v2}, Landroid/os/RemoteException;-><init>(Ljava/lang/String;)V

    .line 190
    .line 191
    .line 192
    throw v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 193
    :cond_8
    :try_start_3
    invoke-interface {p2}, Landroid/database/Cursor;->close()V
    :try_end_3
    .catch Landroid/os/RemoteException; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 194
    .line 195
    .line 196
    :try_start_4
    invoke-virtual {v6}, Landroid/content/ContentProviderClient;->release()Z
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_2
    .catchall {:try_start_4 .. :try_end_4} :catchall_6

    .line 197
    .line 198
    .line 199
    goto :goto_4

    .line 200
    :catchall_0
    move-exception v0

    .line 201
    move-object v2, v0

    .line 202
    :try_start_5
    invoke-interface {p2}, Landroid/database/Cursor;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 203
    .line 204
    .line 205
    goto :goto_3

    .line 206
    :catchall_1
    move-exception v0

    .line 207
    move-object p2, v0

    .line 208
    :try_start_6
    invoke-virtual {v2, p2}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 209
    .line 210
    .line 211
    :goto_3
    throw v2
    :try_end_6
    .catch Landroid/os/RemoteException; {:try_start_6 .. :try_end_6} :catch_0
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 212
    :catchall_2
    move-exception v0

    .line 213
    move-object p0, v0

    .line 214
    :try_start_7
    invoke-virtual {v6}, Landroid/content/ContentProviderClient;->release()Z

    .line 215
    .line 216
    .line 217
    throw p0

    .line 218
    :catch_0
    :cond_9
    invoke-virtual {v6}, Landroid/content/ContentProviderClient;->release()Z
    :try_end_7
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_2
    .catchall {:try_start_7 .. :try_end_7} :catchall_6

    .line 219
    .line 220
    .line 221
    :cond_a
    move-object v3, v1

    .line 222
    :goto_4
    if-eqz v3, :cond_11

    .line 223
    .line 224
    :try_start_8
    invoke-interface {v3}, Landroid/database/Cursor;->moveToFirst()Z

    .line 225
    .line 226
    .line 227
    move-result p2

    .line 228
    if-eqz p2, :cond_11

    .line 229
    .line 230
    invoke-interface {v3, p1}, Landroid/database/Cursor;->getInt(I)I

    .line 231
    .line 232
    .line 233
    move-result p2

    .line 234
    if-lez p2, :cond_e

    .line 235
    .line 236
    const-class v2, Llsb;

    .line 237
    .line 238
    monitor-enter v2
    :try_end_8
    .catch Ljava/lang/Exception; {:try_start_8 .. :try_end_8} :catch_1
    .catchall {:try_start_8 .. :try_end_8} :catchall_5

    .line 239
    :try_start_9
    invoke-interface {v3, p0}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 240
    .line 241
    .line 242
    move-result-object p0

    .line 243
    sput-object p0, Llsb;->g:Ljava/lang/String;

    .line 244
    .line 245
    const-string p0, "loaderVersion"

    .line 246
    .line 247
    invoke-interface {v3, p0}, Landroid/database/Cursor;->getColumnIndex(Ljava/lang/String;)I

    .line 248
    .line 249
    .line 250
    move-result p0

    .line 251
    if-ltz p0, :cond_b

    .line 252
    .line 253
    invoke-interface {v3, p0}, Landroid/database/Cursor;->getInt(I)I

    .line 254
    .line 255
    .line 256
    move-result p0

    .line 257
    sput p0, Llsb;->i:I

    .line 258
    .line 259
    :cond_b
    const-string p0, "disableStandaloneDynamiteLoader2"

    .line 260
    .line 261
    invoke-interface {v3, p0}, Landroid/database/Cursor;->getColumnIndex(Ljava/lang/String;)I

    .line 262
    .line 263
    .line 264
    move-result p0

    .line 265
    if-ltz p0, :cond_d

    .line 266
    .line 267
    invoke-interface {v3, p0}, Landroid/database/Cursor;->getInt(I)I

    .line 268
    .line 269
    .line 270
    move-result p0

    .line 271
    if-nez p0, :cond_c

    .line 272
    .line 273
    move v5, p1

    .line 274
    :cond_c
    sput-boolean v5, Llsb;->h:Z

    .line 275
    .line 276
    move p1, v5

    .line 277
    :cond_d
    monitor-exit v2
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 278
    :try_start_a
    invoke-static {v3}, Llsb;->j(Landroid/database/Cursor;)Z

    .line 279
    .line 280
    .line 281
    move-result p0
    :try_end_a
    .catch Ljava/lang/Exception; {:try_start_a .. :try_end_a} :catch_1
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    .line 282
    if-eqz p0, :cond_e

    .line 283
    .line 284
    goto :goto_6

    .line 285
    :goto_5
    :try_start_b
    monitor-exit v2
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 286
    :try_start_c
    throw p0
    :try_end_c
    .catch Ljava/lang/Exception; {:try_start_c .. :try_end_c} :catch_1
    .catchall {:try_start_c .. :try_end_c} :catchall_5

    .line 287
    :catchall_3
    move-exception v0

    .line 288
    move-object p0, v0

    .line 289
    goto :goto_5

    .line 290
    :cond_e
    move-object v1, v3

    .line 291
    :goto_6
    if-eqz p3, :cond_f

    .line 292
    .line 293
    if-eqz p1, :cond_f

    .line 294
    .line 295
    :try_start_d
    new-instance p0, Llrx;

    .line 296
    .line 297
    const-string p1, "forcing fallback to container DynamiteLoader impl"

    .line 298
    .line 299
    invoke-direct {p0, p1}, Llrx;-><init>(Ljava/lang/String;)V

    .line 300
    .line 301
    .line 302
    throw p0
    :try_end_d
    .catch Ljava/lang/Exception; {:try_start_d .. :try_end_d} :catch_2
    .catchall {:try_start_d .. :try_end_d} :catchall_6

    .line 303
    :cond_f
    if-eqz v1, :cond_10

    .line 304
    .line 305
    invoke-interface {v1}, Landroid/database/Cursor;->close()V

    .line 306
    .line 307
    .line 308
    :cond_10
    move p1, p2

    .line 309
    goto :goto_7

    .line 310
    :cond_11
    :try_start_e
    const-class p0, Llsb;

    .line 311
    .line 312
    monitor-enter p0
    :try_end_e
    .catch Ljava/lang/Exception; {:try_start_e .. :try_end_e} :catch_1
    .catchall {:try_start_e .. :try_end_e} :catchall_5

    .line 313
    if-nez v3, :cond_12

    .line 314
    .line 315
    :try_start_f
    sget-object p2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 316
    .line 317
    sget-object p3, Llsb;->a:Ljava/lang/Boolean;

    .line 318
    .line 319
    invoke-virtual {p2, p3}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    .line 320
    .line 321
    .line 322
    move-result p2

    .line 323
    if-nez p2, :cond_12

    .line 324
    .line 325
    const-string p2, "DynamiteModule"

    .line 326
    .line 327
    const-string p3, "Play services is unavailable. Will not fall back to container v1 loader."

    .line 328
    .line 329
    invoke-static {p2, p3}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 330
    .line 331
    .line 332
    monitor-exit p0

    .line 333
    :goto_7
    return p1

    .line 334
    :cond_12
    monitor-exit p0
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_4

    .line 335
    :try_start_10
    const-string p0, "DynamiteModule"

    .line 336
    .line 337
    const-string p1, "Failed to retrieve remote module version."

    .line 338
    .line 339
    invoke-static {p0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 340
    .line 341
    .line 342
    new-instance p0, Llrx;

    .line 343
    .line 344
    const-string p1, "Failed to connect to dynamite module ContentResolver."

    .line 345
    .line 346
    invoke-direct {p0, p1}, Llrx;-><init>(Ljava/lang/String;)V

    .line 347
    .line 348
    .line 349
    throw p0
    :try_end_10
    .catch Ljava/lang/Exception; {:try_start_10 .. :try_end_10} :catch_1
    .catchall {:try_start_10 .. :try_end_10} :catchall_5

    .line 350
    :goto_8
    :try_start_11
    monitor-exit p0
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_4

    .line 351
    :try_start_12
    throw p1
    :try_end_12
    .catch Ljava/lang/Exception; {:try_start_12 .. :try_end_12} :catch_1
    .catchall {:try_start_12 .. :try_end_12} :catchall_5

    .line 352
    :catchall_4
    move-exception v0

    .line 353
    move-object p1, v0

    .line 354
    goto :goto_8

    .line 355
    :catchall_5
    move-exception v0

    .line 356
    move-object p0, v0

    .line 357
    move-object v1, v3

    .line 358
    goto :goto_a

    .line 359
    :catch_1
    move-exception v0

    .line 360
    move-object p0, v0

    .line 361
    move-object v1, v3

    .line 362
    goto :goto_9

    .line 363
    :catch_2
    move-exception v0

    .line 364
    move-object p0, v0

    .line 365
    :goto_9
    :try_start_13
    instance-of p1, p0, Llrx;

    .line 366
    .line 367
    if-nez p1, :cond_13

    .line 368
    .line 369
    new-instance p1, Llrx;

    .line 370
    .line 371
    const-string p2, "V2 version check failed: "

    .line 372
    .line 373
    invoke-static {p0, p2}, La;->cq(Ljava/lang/Exception;Ljava/lang/String;)Ljava/lang/String;

    .line 374
    .line 375
    .line 376
    move-result-object p2

    .line 377
    invoke-direct {p1, p2, p0}, Llrx;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 378
    .line 379
    .line 380
    throw p1

    .line 381
    :cond_13
    throw p0
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_6

    .line 382
    :catchall_6
    move-exception v0

    .line 383
    move-object p0, v0

    .line 384
    :goto_a
    if-eqz v1, :cond_14

    .line 385
    .line 386
    invoke-interface {v1}, Landroid/database/Cursor;->close()V

    .line 387
    .line 388
    .line 389
    :cond_14
    throw p0
.end method

.method private static g(Landroid/content/Context;Ljava/lang/String;)Llsb;
    .locals 2

    .line 1
    const-string v0, "DynamiteModule"

    .line 2
    .line 3
    const-string v1, "Selected local version of "

    .line 4
    .line 5
    invoke-virtual {v1, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-static {v0, p1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 10
    .line 11
    .line 12
    new-instance p1, Llsb;

    .line 13
    .line 14
    invoke-direct {p1, p0}, Llsb;-><init>(Landroid/content/Context;)V

    .line 15
    .line 16
    .line 17
    return-object p1
.end method

.method private static h(Landroid/content/Context;Ljava/lang/String;I)Llsb;
    .locals 6

    .line 1
    const-string v0, "Selected remote version of "

    .line 2
    .line 3
    const-string v1, ", version >= "

    .line 4
    .line 5
    invoke-static {p2, p1, v0, v1}, Ldkc;->i(ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    const-string v1, "DynamiteModule"

    .line 10
    .line 11
    invoke-static {v1, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 12
    .line 13
    .line 14
    invoke-static {p0}, Llsb;->l(Landroid/content/Context;)Llsc;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    if-eqz v0, :cond_a

    .line 19
    .line 20
    :try_start_0
    invoke-virtual {v0}, Llsc;->e()I

    .line 21
    .line 22
    .line 23
    move-result v2
    :try_end_0
    .catch Ljava/lang/NoClassDefFoundError; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/VerifyError; {:try_start_0 .. :try_end_0} :catch_0

    .line 24
    const/4 v3, 0x3

    .line 25
    const/4 v4, 0x0

    .line 26
    const-string v5, "com.google.android.gms.dynamic.IObjectWrapper"

    .line 27
    .line 28
    if-lt v2, v3, :cond_3

    .line 29
    .line 30
    :try_start_1
    sget-object v1, Llsb;->k:Ljava/lang/ThreadLocal;

    .line 31
    .line 32
    invoke-virtual {v1}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    check-cast v1, Lxyt;

    .line 37
    .line 38
    if-eqz v1, :cond_2

    .line 39
    .line 40
    new-instance v2, Llro;

    .line 41
    .line 42
    invoke-direct {v2, p0}, Llro;-><init>(Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    iget-object p0, v1, Lxyt;->a:Ljava/lang/Object;

    .line 46
    .line 47
    new-instance v1, Llro;

    .line 48
    .line 49
    invoke-direct {v1, p0}, Llro;-><init>(Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v0}, Lemk;->a()Landroid/os/Parcel;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    invoke-static {p0, v2}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {p0, p1}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {p0, p2}, Landroid/os/Parcel;->writeInt(I)V

    .line 63
    .line 64
    .line 65
    invoke-static {p0, v1}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 66
    .line 67
    .line 68
    const/16 p1, 0x8

    .line 69
    .line 70
    invoke-virtual {v0, p1, p0}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    invoke-virtual {p0}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    if-eqz p1, :cond_1

    .line 79
    .line 80
    invoke-interface {p1, v5}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 81
    .line 82
    .line 83
    move-result-object p2

    .line 84
    instance-of v0, p2, Llrp;

    .line 85
    .line 86
    if-eqz v0, :cond_0

    .line 87
    .line 88
    move-object v4, p2

    .line 89
    check-cast v4, Llrp;

    .line 90
    .line 91
    goto :goto_0

    .line 92
    :cond_0
    new-instance v4, Llrn;

    .line 93
    .line 94
    invoke-direct {v4, p1}, Llrn;-><init>(Landroid/os/IBinder;)V

    .line 95
    .line 96
    .line 97
    :cond_1
    :goto_0
    invoke-virtual {p0}, Landroid/os/Parcel;->recycle()V

    .line 98
    .line 99
    .line 100
    goto/16 :goto_3

    .line 101
    .line 102
    :cond_2
    new-instance p0, Llrx;

    .line 103
    .line 104
    const-string p1, "No cached result cursor holder"

    .line 105
    .line 106
    invoke-direct {p0, p1}, Llrx;-><init>(Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    throw p0

    .line 110
    :cond_3
    const/4 v3, 0x2

    .line 111
    if-ne v2, v3, :cond_6

    .line 112
    .line 113
    const-string v2, "IDynamite loader version = 2"

    .line 114
    .line 115
    invoke-static {v1, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 116
    .line 117
    .line 118
    new-instance v1, Llro;

    .line 119
    .line 120
    invoke-direct {v1, p0}, Llro;-><init>(Ljava/lang/Object;)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {v0}, Lemk;->a()Landroid/os/Parcel;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    invoke-static {p0, v1}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 128
    .line 129
    .line 130
    invoke-virtual {p0, p1}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    invoke-virtual {p0, p2}, Landroid/os/Parcel;->writeInt(I)V

    .line 134
    .line 135
    .line 136
    const/4 p1, 0x4

    .line 137
    invoke-virtual {v0, p1, p0}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 138
    .line 139
    .line 140
    move-result-object p0

    .line 141
    invoke-virtual {p0}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 142
    .line 143
    .line 144
    move-result-object p1

    .line 145
    if-eqz p1, :cond_5

    .line 146
    .line 147
    invoke-interface {p1, v5}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 148
    .line 149
    .line 150
    move-result-object p2

    .line 151
    instance-of v0, p2, Llrp;

    .line 152
    .line 153
    if-eqz v0, :cond_4

    .line 154
    .line 155
    move-object v4, p2

    .line 156
    check-cast v4, Llrp;

    .line 157
    .line 158
    goto :goto_1

    .line 159
    :cond_4
    new-instance v4, Llrn;

    .line 160
    .line 161
    invoke-direct {v4, p1}, Llrn;-><init>(Landroid/os/IBinder;)V

    .line 162
    .line 163
    .line 164
    :cond_5
    :goto_1
    invoke-virtual {p0}, Landroid/os/Parcel;->recycle()V

    .line 165
    .line 166
    .line 167
    goto :goto_3

    .line 168
    :cond_6
    const-string v2, "Dynamite loader version < 2, falling back to createModuleContext"

    .line 169
    .line 170
    invoke-static {v1, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 171
    .line 172
    .line 173
    new-instance v1, Llro;

    .line 174
    .line 175
    invoke-direct {v1, p0}, Llro;-><init>(Ljava/lang/Object;)V

    .line 176
    .line 177
    .line 178
    invoke-virtual {v0}, Lemk;->a()Landroid/os/Parcel;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    invoke-static {p0, v1}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 183
    .line 184
    .line 185
    invoke-virtual {p0, p1}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    invoke-virtual {p0, p2}, Landroid/os/Parcel;->writeInt(I)V

    .line 189
    .line 190
    .line 191
    invoke-virtual {v0, v3, p0}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    invoke-virtual {p0}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 196
    .line 197
    .line 198
    move-result-object p1

    .line 199
    if-eqz p1, :cond_8

    .line 200
    .line 201
    invoke-interface {p1, v5}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 202
    .line 203
    .line 204
    move-result-object p2

    .line 205
    instance-of v0, p2, Llrp;

    .line 206
    .line 207
    if-eqz v0, :cond_7

    .line 208
    .line 209
    move-object v4, p2

    .line 210
    check-cast v4, Llrp;

    .line 211
    .line 212
    goto :goto_2

    .line 213
    :cond_7
    new-instance v4, Llrn;

    .line 214
    .line 215
    invoke-direct {v4, p1}, Llrn;-><init>(Landroid/os/IBinder;)V

    .line 216
    .line 217
    .line 218
    :cond_8
    :goto_2
    invoke-virtual {p0}, Landroid/os/Parcel;->recycle()V

    .line 219
    .line 220
    .line 221
    :goto_3
    invoke-static {v4}, Llro;->b(Llrp;)Ljava/lang/Object;

    .line 222
    .line 223
    .line 224
    move-result-object p0

    .line 225
    if-eqz p0, :cond_9

    .line 226
    .line 227
    new-instance p1, Llsb;

    .line 228
    .line 229
    check-cast p0, Landroid/content/Context;

    .line 230
    .line 231
    invoke-direct {p1, p0}, Llsb;-><init>(Landroid/content/Context;)V

    .line 232
    .line 233
    .line 234
    return-object p1

    .line 235
    :cond_9
    new-instance p0, Llrx;

    .line 236
    .line 237
    const-string p1, "Failed to load remote module."

    .line 238
    .line 239
    invoke-direct {p0, p1}, Llrx;-><init>(Ljava/lang/String;)V

    .line 240
    .line 241
    .line 242
    throw p0
    :try_end_1
    .catch Ljava/lang/NoClassDefFoundError; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/VerifyError; {:try_start_1 .. :try_end_1} :catch_0

    .line 243
    :catch_0
    move-exception p0

    .line 244
    goto :goto_4

    .line 245
    :catch_1
    move-exception p0

    .line 246
    :goto_4
    new-instance p1, Llrx;

    .line 247
    .line 248
    const-string p2, "Error during dynamite loading"

    .line 249
    .line 250
    invoke-direct {p1, p2, p0}, Llrx;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 251
    .line 252
    .line 253
    throw p1

    .line 254
    :cond_a
    new-instance p0, Llrx;

    .line 255
    .line 256
    const-string p1, "Failed to create IDynamiteLoader."

    .line 257
    .line 258
    invoke-direct {p0, p1}, Llrx;-><init>(Ljava/lang/String;)V

    .line 259
    .line 260
    .line 261
    throw p0
.end method

.method private static i(Ljava/lang/ClassLoader;)V
    .locals 2

    .line 1
    :try_start_0
    const-string v0, "com.google.android.gms.dynamiteloader.DynamiteLoaderV2"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljava/lang/ClassLoader;->loadClass(Ljava/lang/String;)Ljava/lang/Class;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-virtual {p0, v0}, Ljava/lang/Class;->getConstructor([Ljava/lang/Class;)Ljava/lang/reflect/Constructor;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-virtual {p0, v0}, Ljava/lang/reflect/Constructor;->newInstance([Ljava/lang/Object;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Landroid/os/IBinder;

    .line 17
    .line 18
    if-eqz p0, :cond_1

    .line 19
    .line 20
    const-string v0, "com.google.android.gms.dynamite.IDynamiteLoaderV2"

    .line 21
    .line 22
    invoke-interface {p0, v0}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    instance-of v1, v0, Llsd;

    .line 27
    .line 28
    if-eqz v1, :cond_0

    .line 29
    .line 30
    check-cast v0, Llsd;

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    new-instance v0, Llsd;

    .line 34
    .line 35
    invoke-direct {v0, p0}, Llsd;-><init>(Landroid/os/IBinder;)V

    .line 36
    .line 37
    .line 38
    :cond_1
    :goto_0
    sput-object v0, Llsb;->o:Llsd;
    :try_end_0
    .catch Ljava/lang/ClassNotFoundException; {:try_start_0 .. :try_end_0} :catch_4
    .catch Ljava/lang/IllegalAccessException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/lang/InstantiationException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/NoSuchMethodException; {:try_start_0 .. :try_end_0} :catch_0

    .line 39
    .line 40
    return-void

    .line 41
    :catch_0
    move-exception p0

    .line 42
    goto :goto_1

    .line 43
    :catch_1
    move-exception p0

    .line 44
    goto :goto_1

    .line 45
    :catch_2
    move-exception p0

    .line 46
    goto :goto_1

    .line 47
    :catch_3
    move-exception p0

    .line 48
    goto :goto_1

    .line 49
    :catch_4
    move-exception p0

    .line 50
    :goto_1
    new-instance v0, Llrx;

    .line 51
    .line 52
    const-string v1, "Failed to instantiate dynamite loader"

    .line 53
    .line 54
    invoke-direct {v0, v1, p0}, Llrx;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 55
    .line 56
    .line 57
    throw v0
.end method

.method private static j(Landroid/database/Cursor;)Z
    .locals 2

    .line 1
    sget-object v0, Llsb;->k:Ljava/lang/ThreadLocal;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxyt;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v1, v0, Lxyt;->a:Ljava/lang/Object;

    .line 12
    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    iput-object p0, v0, Lxyt;->a:Ljava/lang/Object;

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method

.method private static k(Landroid/content/Context;)Z
    .locals 6

    .line 1
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 2
    .line 3
    sget-object v1, Llsb;->a:Ljava/lang/Boolean;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v1, 0x1

    .line 10
    if-nez v0, :cond_3

    .line 11
    .line 12
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 13
    .line 14
    sget-object v2, Llsb;->j:Ljava/lang/Boolean;

    .line 15
    .line 16
    invoke-virtual {v0, v2}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-nez v0, :cond_3

    .line 21
    .line 22
    sget-object v0, Llsb;->j:Ljava/lang/Boolean;

    .line 23
    .line 24
    const-string v2, "DynamiteModule"

    .line 25
    .line 26
    const/4 v3, 0x0

    .line 27
    if-nez v0, :cond_2

    .line 28
    .line 29
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-static {}, Llqe;->i()Z

    .line 34
    .line 35
    .line 36
    move-result v4

    .line 37
    if-eq v1, v4, :cond_0

    .line 38
    .line 39
    move v4, v3

    .line 40
    goto :goto_0

    .line 41
    :cond_0
    const/high16 v4, 0x10000000

    .line 42
    .line 43
    :goto_0
    const-string v5, "com.google.android.gms.chimera"

    .line 44
    .line 45
    invoke-virtual {v0, v5, v4}, Landroid/content/pm/PackageManager;->resolveContentProvider(Ljava/lang/String;I)Landroid/content/pm/ProviderInfo;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    sget-object v4, Llid;->d:Llid;

    .line 50
    .line 51
    const v5, 0x989680

    .line 52
    .line 53
    .line 54
    invoke-virtual {v4, p0, v5}, Llid;->k(Landroid/content/Context;I)I

    .line 55
    .line 56
    .line 57
    move-result p0

    .line 58
    if-nez p0, :cond_1

    .line 59
    .line 60
    if-eqz v0, :cond_1

    .line 61
    .line 62
    const-string p0, "com.google.android.gms"

    .line 63
    .line 64
    iget-object v4, v0, Landroid/content/pm/ProviderInfo;->packageName:Ljava/lang/String;

    .line 65
    .line 66
    invoke-virtual {p0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    move-result p0

    .line 70
    if-eqz p0, :cond_1

    .line 71
    .line 72
    move v3, v1

    .line 73
    :cond_1
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    sput-object p0, Llsb;->j:Ljava/lang/Boolean;

    .line 78
    .line 79
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 80
    .line 81
    .line 82
    if-eqz v3, :cond_2

    .line 83
    .line 84
    iget-object p0, v0, Landroid/content/pm/ProviderInfo;->applicationInfo:Landroid/content/pm/ApplicationInfo;

    .line 85
    .line 86
    if-eqz p0, :cond_2

    .line 87
    .line 88
    iget-object p0, v0, Landroid/content/pm/ProviderInfo;->applicationInfo:Landroid/content/pm/ApplicationInfo;

    .line 89
    .line 90
    iget p0, p0, Landroid/content/pm/ApplicationInfo;->flags:I

    .line 91
    .line 92
    and-int/lit16 p0, p0, 0x81

    .line 93
    .line 94
    if-nez p0, :cond_2

    .line 95
    .line 96
    const-string p0, "Non-system-image GmsCore APK, forcing V1"

    .line 97
    .line 98
    invoke-static {v2, p0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 99
    .line 100
    .line 101
    sput-boolean v1, Llsb;->h:Z

    .line 102
    .line 103
    :cond_2
    move v1, v3

    .line 104
    if-nez v1, :cond_3

    .line 105
    .line 106
    const-string p0, "Invalid GmsCore APK, remote loading disabled."

    .line 107
    .line 108
    invoke-static {v2, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 109
    .line 110
    .line 111
    :cond_3
    return v1
.end method

.method private static l(Landroid/content/Context;)Llsc;
    .locals 5

    .line 1
    const-string v0, "Failed to load IDynamiteLoader from GmsCore: "

    .line 2
    .line 3
    const-class v1, Llsb;

    .line 4
    .line 5
    monitor-enter v1

    .line 6
    :try_start_0
    sget-object v2, Llsb;->n:Llsc;

    .line 7
    .line 8
    if-eqz v2, :cond_0

    .line 9
    .line 10
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    goto :goto_2

    .line 12
    :cond_0
    const/4 v2, 0x0

    .line 13
    :try_start_1
    const-string v3, "com.google.android.gms"

    .line 14
    .line 15
    const/4 v4, 0x3

    .line 16
    invoke-virtual {p0, v3, v4}, Landroid/content/Context;->createPackageContext(Ljava/lang/String;I)Landroid/content/Context;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-virtual {p0}, Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    const-string v3, "com.google.android.gms.chimera.container.DynamiteLoaderImpl"

    .line 25
    .line 26
    invoke-virtual {p0, v3}, Ljava/lang/ClassLoader;->loadClass(Ljava/lang/String;)Ljava/lang/Class;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    invoke-virtual {p0}, Ljava/lang/Class;->newInstance()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    check-cast p0, Landroid/os/IBinder;

    .line 35
    .line 36
    if-nez p0, :cond_1

    .line 37
    .line 38
    move-object v3, v2

    .line 39
    goto :goto_0

    .line 40
    :cond_1
    const-string v3, "com.google.android.gms.dynamite.IDynamiteLoader"

    .line 41
    .line 42
    invoke-interface {p0, v3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    instance-of v4, v3, Llsc;

    .line 47
    .line 48
    if-eqz v4, :cond_2

    .line 49
    .line 50
    check-cast v3, Llsc;

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_2
    new-instance v3, Llsc;

    .line 54
    .line 55
    invoke-direct {v3, p0}, Llsc;-><init>(Landroid/os/IBinder;)V

    .line 56
    .line 57
    .line 58
    :goto_0
    if-eqz v3, :cond_3

    .line 59
    .line 60
    sput-object v3, Llsb;->n:Llsc;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/lang/NoClassDefFoundError; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/VerifyError; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 61
    .line 62
    :try_start_2
    monitor-exit v1

    .line 63
    move-object v2, v3

    .line 64
    goto :goto_2

    .line 65
    :catch_0
    move-exception p0

    .line 66
    goto :goto_1

    .line 67
    :catch_1
    move-exception p0

    .line 68
    goto :goto_1

    .line 69
    :catch_2
    move-exception p0

    .line 70
    :goto_1
    const-string v3, "DynamiteModule"

    .line 71
    .line 72
    invoke-virtual {p0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    new-instance v4, Ljava/lang/StringBuilder;

    .line 77
    .line 78
    invoke-direct {v4, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v4, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 82
    .line 83
    .line 84
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    invoke-static {v3, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 89
    .line 90
    .line 91
    :cond_3
    monitor-exit v1

    .line 92
    :goto_2
    return-object v2

    .line 93
    :goto_3
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 94
    throw p0

    .line 95
    :catchall_0
    move-exception p0

    .line 96
    goto :goto_3
.end method


# virtual methods
.method public final c(Ljava/lang/String;)Landroid/os/IBinder;
    .locals 1

    .line 1
    :try_start_0
    iget-object p0, p0, Llsb;->e:Landroid/content/Context;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {p0, p1}, Ljava/lang/ClassLoader;->loadClass(Ljava/lang/String;)Ljava/lang/Class;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-virtual {p0}, Ljava/lang/Class;->newInstance()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Landroid/os/IBinder;
    :try_end_0
    .catch Ljava/lang/ClassNotFoundException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/InstantiationException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/IllegalAccessException; {:try_start_0 .. :try_end_0} :catch_0

    .line 16
    .line 17
    return-object p0

    .line 18
    :catch_0
    move-exception p0

    .line 19
    goto :goto_0

    .line 20
    :catch_1
    move-exception p0

    .line 21
    goto :goto_0

    .line 22
    :catch_2
    move-exception p0

    .line 23
    :goto_0
    const-string v0, "Failed to instantiate module class: "

    .line 24
    .line 25
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    new-instance v0, Llrx;

    .line 30
    .line 31
    invoke-direct {v0, p1, p0}, Llrx;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 32
    .line 33
    .line 34
    throw v0
.end method
