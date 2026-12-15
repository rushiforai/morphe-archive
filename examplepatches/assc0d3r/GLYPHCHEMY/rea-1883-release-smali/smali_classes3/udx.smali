.class public final Ludx;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final c:Lxhg;


# instance fields
.field public final a:Labza;

.field public final b:Ljava/util/concurrent/Executor;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/mdi/privatearatea/PrivateArateaClientAstreaImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ludx;->c:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Labza;Lyce;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ludx;->a:Labza;

    .line 5
    .line 6
    new-instance p1, Lycn;

    .line 7
    .line 8
    invoke-direct {p1, p2}, Lycn;-><init>(Ljava/util/concurrent/Executor;)V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Ludx;->b:Ljava/util/concurrent/Executor;

    .line 12
    .line 13
    return-void
.end method

.method public static a(Ljava/io/Closeable;)V
    .locals 7

    .line 1
    :try_start_0
    invoke-interface {p0}, Ljava/io/Closeable;->close()V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 2
    .line 3
    .line 4
    goto :goto_0

    .line 5
    :catch_0
    move-exception v0

    .line 6
    move-object v6, v0

    .line 7
    sget-object p0, Ludx;->c:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const/16 v4, 0xe5

    .line 14
    .line 15
    const-string v5, "PrivateArateaClientAstreaImpl.java"

    .line 16
    .line 17
    const-string v1, "Failed to close PFD pipe."

    .line 18
    .line 19
    const-string v2, "com/google/android/libraries/mdi/privatearatea/PrivateArateaClientAstreaImpl"

    .line 20
    .line 21
    const-string v3, "closeQuietly"

    .line 22
    .line 23
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 24
    .line 25
    .line 26
    :goto_0
    return-void
.end method
