.class public final Lsjh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:J

.field final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;JI)V
    .locals 0

    .line 15
    iput p4, p0, Lsjh;->$cid:I

    iput-wide p2, p0, Lsjh;->a:J

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lsjh;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;JI[B)V
    .locals 0

    .line 1
    iput p4, p0, Lsjh;->$cid:I

    .line 2
    .line 3
    iput-wide p2, p0, Lsjh;->a:J

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lsjh;->b:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Ltfm;JI)V
    .locals 0

    .line 14
    iput p4, p0, Lsjh;->$cid:I

    iput-object p1, p0, Lsjh;->b:Ljava/lang/Object;

    iput-wide p2, p0, Lsjh;->a:J

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    iget p0, p0, Lsjh;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    const-string p0, "t"

    .line 9
    .line 10
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    sget-object p0, Ltfm;->a:Lxhg;

    .line 14
    .line 15
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, Lxhd;

    .line 20
    .line 21
    invoke-interface {p0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    const/16 p1, 0x60

    .line 26
    .line 27
    const-string v0, "AsrSessionManager.kt"

    .line 28
    .line 29
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSessionManager$resetAndStart$<anonymous>"

    .line 30
    .line 31
    const-string v2, "onFailure"

    .line 32
    .line 33
    invoke-interface {p0, v1, v2, p1, v0}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    check-cast p0, Lxhd;

    .line 38
    .line 39
    const-string p1, "ASR Restart without reuse failed [SD]"

    .line 40
    .line 41
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 46
    .line 47
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    const/16 v4, 0x2e0

    .line 52
    .line 53
    const-string v5, "UserFeatureCache.java"

    .line 54
    .line 55
    const-string v1, "updateSerializedDataAsync() failed"

    .line 56
    .line 57
    const-string v2, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache$3"

    .line 58
    .line 59
    const-string v3, "onFailure"

    .line 60
    .line 61
    move-object v6, p1

    .line 62
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_1
    move-object v6, p1

    .line 67
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 68
    .line 69
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    const/16 v4, 0x305

    .line 74
    .line 75
    const-string v5, "UserFeatureCache.java"

    .line 76
    .line 77
    const-string v1, "putSerializedDataAsync() failed"

    .line 78
    .line 79
    const-string v2, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache$4"

    .line 80
    .line 81
    const-string v3, "onFailure"

    .line 82
    .line 83
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 84
    .line 85
    .line 86
    :goto_0
    return-void
.end method

.method public final synthetic b(Ljava/lang/Object;)V
    .locals 7

    .line 1
    iget v0, p0, Lsjh;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    check-cast p1, Ljava/lang/Void;

    .line 9
    .line 10
    iget-wide v2, p0, Lsjh;->a:J

    .line 11
    .line 12
    iget-object p0, p0, Lsjh;->b:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast p0, Ltfm;

    .line 15
    .line 16
    iget-object p1, p0, Ltfm;->c:Lmph;

    .line 17
    .line 18
    invoke-interface {p1}, Lmph;->a()J

    .line 19
    .line 20
    .line 21
    move-result-wide v4

    .line 22
    sub-long/2addr v4, v2

    .line 23
    sget-object p1, Ltfm;->a:Lxhg;

    .line 24
    .line 25
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    const/16 v0, 0x58

    .line 30
    .line 31
    const-string v2, "AsrSessionManager.kt"

    .line 32
    .line 33
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSessionManager$resetAndStart$<anonymous>"

    .line 34
    .line 35
    const-string v6, "onSuccess"

    .line 36
    .line 37
    invoke-interface {p1, v3, v6, v0, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    check-cast p1, Lxhd;

    .line 42
    .line 43
    const-string v0, "ASR Restart without reuse took %d ms [SD]"

    .line 44
    .line 45
    invoke-interface {p1, v0, v4, v5}, Lxhd;->v(Ljava/lang/String;J)V

    .line 46
    .line 47
    .line 48
    sget-object p1, Lsni;->aD:Lsni;

    .line 49
    .line 50
    invoke-static {v4, v5}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    new-array v1, v1, [Ljava/lang/Object;

    .line 55
    .line 56
    const/4 v2, 0x0

    .line 57
    aput-object v0, v1, v2

    .line 58
    .line 59
    iget-object p0, p0, Ltfm;->b:Lqhw;

    .line 60
    .line 61
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_0
    iget-wide v0, p0, Lsjh;->a:J

    .line 66
    .line 67
    iget-object p0, p0, Lsjh;->b:Ljava/lang/Object;

    .line 68
    .line 69
    check-cast p1, [B

    .line 70
    .line 71
    check-cast p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;

    .line 72
    .line 73
    invoke-virtual {p0, v0, v1, p1}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->l(J[B)V

    .line 74
    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_1
    iget-wide v0, p0, Lsjh;->a:J

    .line 78
    .line 79
    iget-object p0, p0, Lsjh;->b:Ljava/lang/Object;

    .line 80
    .line 81
    check-cast p1, [B

    .line 82
    .line 83
    check-cast p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;

    .line 84
    .line 85
    invoke-virtual {p0, v0, v1, p1}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->l(J[B)V

    .line 86
    .line 87
    .line 88
    :goto_0
    return-void
.end method
