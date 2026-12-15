.class public final Lrcp;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/protoutils/ProtoUtils"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrcp;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Laayo;[B)Laayi;
    .locals 7

    .line 1
    const/4 p0, 0x0

    .line 2
    if-eqz p2, :cond_0

    .line 3
    .line 4
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-interface {p1, p2, v0}, Laayo;->j([BLaawt;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 12
    goto :goto_1

    .line 13
    :catch_0
    move-exception v0

    .line 14
    goto :goto_0

    .line 15
    :catch_1
    move-exception v0

    .line 16
    :goto_0
    move-object p1, v0

    .line 17
    move-object v6, p1

    .line 18
    sget-object p1, Lrcp;->a:Lxhg;

    .line 19
    .line 20
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    const/16 v4, 0x20

    .line 25
    .line 26
    const-string v5, "ProtoUtils.java"

    .line 27
    .line 28
    const-string v1, "Failed to deserialize proto"

    .line 29
    .line 30
    const-string v2, "com/google/android/libraries/inputmethod/protoutils/ProtoUtils"

    .line 31
    .line 32
    const-string v3, "fromByteArray"

    .line 33
    .line 34
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 35
    .line 36
    .line 37
    :cond_0
    :goto_1
    return-object p0
.end method

.method public final b(Laayi;)[B
    .locals 7

    .line 1
    const/4 p0, 0x0

    .line 2
    if-eqz p1, :cond_0

    .line 3
    .line 4
    :try_start_0
    invoke-interface {p1}, Laayi;->j()[B

    .line 5
    .line 6
    .line 7
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 8
    return-object p0

    .line 9
    :catch_0
    move-exception v0

    .line 10
    move-object v6, v0

    .line 11
    sget-object p1, Lrcp;->a:Lxhg;

    .line 12
    .line 13
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    const/16 v4, 0x32

    .line 18
    .line 19
    const-string v5, "ProtoUtils.java"

    .line 20
    .line 21
    const-string v1, "Failed to serialize proto"

    .line 22
    .line 23
    const-string v2, "com/google/android/libraries/inputmethod/protoutils/ProtoUtils"

    .line 24
    .line 25
    const-string v3, "toByteArray"

    .line 26
    .line 27
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 28
    .line 29
    .line 30
    :cond_0
    return-object p0
.end method
