.class public final Lnia;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/base/CloseableUtil"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnia;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Ljava/lang/AutoCloseable;)V
    .locals 7

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    instance-of v0, p0, Lobz;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    move-object v0, p0

    .line 8
    check-cast v0, Lobz;

    .line 9
    .line 10
    sget-object v1, Lobw;->b:Lobw;

    .line 11
    .line 12
    invoke-virtual {v1, v0}, Lobw;->c(Lobz;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    :try_start_0
    invoke-interface {p0}, Ljava/lang/AutoCloseable;->close()V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :catch_0
    move-exception v0

    .line 20
    move-object v6, v0

    .line 21
    sget-object p0, Lnia;->a:Lxhg;

    .line 22
    .line 23
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    const/16 v4, 0x1d

    .line 28
    .line 29
    const-string v5, "CloseableUtil.java"

    .line 30
    .line 31
    const-string v1, "Failed to close Closeable"

    .line 32
    .line 33
    const-string v2, "com/google/android/libraries/inputmethod/base/CloseableUtil"

    .line 34
    .line 35
    const-string v3, "closeQuietly"

    .line 36
    .line 37
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 38
    .line 39
    .line 40
    :cond_1
    :goto_0
    return-void

    .line 41
    :catch_1
    move-exception v0

    .line 42
    move-object p0, v0

    .line 43
    throw p0
.end method
