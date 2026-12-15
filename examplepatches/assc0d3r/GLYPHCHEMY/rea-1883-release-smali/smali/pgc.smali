.class public final Lpgc;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lpgc;

.field public static final b:Lpgc;

.field public static final c:Lpgc;

.field public static final d:Lpgc;

.field public static final e:Lpgc;

.field public static final f:Lpgc;

.field public static final g:Lpgc;

.field public static final h:Lpgc;

.field private static final j:Lxhg;


# instance fields
.field public final i:Lpgb;

.field private final k:Lwze;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/inputcontext/InputContextChangeReason"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpgc;->j:Lxhg;

    .line 8
    .line 9
    new-instance v0, Lpgc;

    .line 10
    .line 11
    sget-object v1, Lpgb;->a:Lpgb;

    .line 12
    .line 13
    invoke-direct {v0, v1}, Lpgc;-><init>(Lpgb;)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Lpgc;->a:Lpgc;

    .line 17
    .line 18
    new-instance v0, Lpgc;

    .line 19
    .line 20
    sget-object v1, Lpgb;->b:Lpgb;

    .line 21
    .line 22
    invoke-direct {v0, v1}, Lpgc;-><init>(Lpgb;)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lpgc;->b:Lpgc;

    .line 26
    .line 27
    new-instance v0, Lpgc;

    .line 28
    .line 29
    sget-object v1, Lpgb;->c:Lpgb;

    .line 30
    .line 31
    invoke-direct {v0, v1}, Lpgc;-><init>(Lpgb;)V

    .line 32
    .line 33
    .line 34
    sput-object v0, Lpgc;->c:Lpgc;

    .line 35
    .line 36
    new-instance v0, Lpgc;

    .line 37
    .line 38
    sget-object v1, Lpgb;->f:Lpgb;

    .line 39
    .line 40
    invoke-direct {v0, v1}, Lpgc;-><init>(Lpgb;)V

    .line 41
    .line 42
    .line 43
    sput-object v0, Lpgc;->d:Lpgc;

    .line 44
    .line 45
    new-instance v0, Lpgc;

    .line 46
    .line 47
    sget-object v1, Lpgb;->g:Lpgb;

    .line 48
    .line 49
    invoke-direct {v0, v1}, Lpgc;-><init>(Lpgb;)V

    .line 50
    .line 51
    .line 52
    sput-object v0, Lpgc;->e:Lpgc;

    .line 53
    .line 54
    new-instance v0, Lpgc;

    .line 55
    .line 56
    sget-object v1, Lpgb;->h:Lpgb;

    .line 57
    .line 58
    invoke-direct {v0, v1}, Lpgc;-><init>(Lpgb;)V

    .line 59
    .line 60
    .line 61
    sput-object v0, Lpgc;->f:Lpgc;

    .line 62
    .line 63
    new-instance v0, Lpgc;

    .line 64
    .line 65
    sget-object v1, Lpgb;->d:Lpgb;

    .line 66
    .line 67
    invoke-direct {v0, v1}, Lpgc;-><init>(Lpgb;)V

    .line 68
    .line 69
    .line 70
    sput-object v0, Lpgc;->g:Lpgc;

    .line 71
    .line 72
    new-instance v0, Lpgc;

    .line 73
    .line 74
    sget-object v1, Lpgb;->e:Lpgb;

    .line 75
    .line 76
    invoke-direct {v0, v1}, Lpgc;-><init>(Lpgb;)V

    .line 77
    .line 78
    .line 79
    sput-object v0, Lpgc;->h:Lpgc;

    .line 80
    .line 81
    return-void
.end method

.method public constructor <init>(Lpgb;)V
    .locals 1

    .line 9
    sget-object v0, Lxei;->b:Lwze;

    invoke-direct {p0, p1, v0}, Lpgc;-><init>(Lpgb;Lwze;)V

    return-void
.end method

.method public constructor <init>(Lpgb;Lwze;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpgc;->i:Lpgb;

    .line 5
    .line 6
    iput-object p2, p0, Lpgc;->k:Lwze;

    .line 7
    .line 8
    return-void
.end method

.method public static a(Lpgb;)Lpgc;
    .locals 2

    .line 1
    new-instance v0, Lwza;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 5
    .line 6
    .line 7
    invoke-static {p0, v0}, Lpjh;->k(Lpgb;Lwza;)Lpgc;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public static b(Lpgb;)Z
    .locals 1

    .line 1
    sget-object v0, Lpgb;->c:Lpgb;

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public static c(Lpgc;)Z
    .locals 1

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    iget-object p0, p0, Lpgc;->i:Lpgb;

    .line 4
    .line 5
    sget-object v0, Lpgb;->b:Lpgb;

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Lpgb;->h:Lpgb;

    .line 10
    .line 11
    if-ne p0, v0, :cond_1

    .line 12
    .line 13
    :cond_0
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_1
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method public static d(Lpgc;)Z
    .locals 1

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    iget-object p0, p0, Lpgc;->i:Lpgb;

    .line 4
    .line 5
    sget-object v0, Lpgb;->d:Lpgb;

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Lpgb;->e:Lpgb;

    .line 10
    .line 11
    if-ne p0, v0, :cond_1

    .line 12
    .line 13
    :cond_0
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_1
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method


# virtual methods
.method public final e(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    :try_start_0
    iget-object v1, p0, Lpgc;->k:Lwze;

    .line 3
    .line 4
    invoke-virtual {v1, p1, v0}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    invoke-virtual {p2, v1}, Ljava/lang/Class;->cast(Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/ClassCastException; {:try_start_0 .. :try_end_0} :catch_0

    .line 12
    goto :goto_0

    .line 13
    :catch_0
    move-exception v1

    .line 14
    sget-object v2, Lpgc;->j:Lxhg;

    .line 15
    .line 16
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    check-cast v2, Lxhd;

    .line 21
    .line 22
    invoke-interface {v2, v1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    check-cast v1, Lxhd;

    .line 27
    .line 28
    const/16 v2, 0x9a

    .line 29
    .line 30
    const-string v3, "InputContextChangeReason.java"

    .line 31
    .line 32
    const-string v4, "com/google/android/libraries/inputmethod/inputcontext/InputContextChangeReason"

    .line 33
    .line 34
    const-string v5, "getPayload"

    .line 35
    .line 36
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    check-cast v1, Lxhd;

    .line 41
    .line 42
    iget-object p0, p0, Lpgc;->k:Lwze;

    .line 43
    .line 44
    invoke-virtual {p0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    const-string p1, "Cannot cast %s to %s"

    .line 49
    .line 50
    invoke-interface {v1, p1, p0, p2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    :goto_0
    return-object v0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    instance-of v0, p1, Lpgc;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    move-object v0, p1

    .line 7
    check-cast v0, Lpgc;

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    if-eq p0, p1, :cond_0

    .line 11
    .line 12
    iget-object p1, p0, Lpgc;->i:Lpgb;

    .line 13
    .line 14
    iget-object v3, v0, Lpgc;->i:Lpgb;

    .line 15
    .line 16
    if-ne p1, v3, :cond_1

    .line 17
    .line 18
    iget-object p0, p0, Lpgc;->k:Lwze;

    .line 19
    .line 20
    iget-object p1, v0, Lpgc;->k:Lwze;

    .line 21
    .line 22
    invoke-static {p0, p1}, Lwcs;->X(Ljava/util/Map;Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    if-eqz p0, :cond_1

    .line 27
    .line 28
    :cond_0
    move v1, v2

    .line 29
    :cond_1
    return v1
.end method

.method public final hashCode()I
    .locals 3

    .line 1
    iget-object v0, p0, Lpgc;->i:Lpgb;

    .line 2
    .line 3
    iget-object p0, p0, Lpgc;->k:Lwze;

    .line 4
    .line 5
    const/4 v1, 0x2

    .line 6
    new-array v1, v1, [Ljava/lang/Object;

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    aput-object v0, v1, v2

    .line 10
    .line 11
    const/4 v0, 0x1

    .line 12
    aput-object p0, v1, v0

    .line 13
    .line 14
    invoke-static {v1}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    new-instance v0, Lwrj;

    .line 2
    .line 3
    const-string v1, "InputContextChangeReason"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lwrj;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const-string v1, "cause"

    .line 9
    .line 10
    iget-object v2, p0, Lpgc;->i:Lpgb;

    .line 11
    .line 12
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    const-string v1, "payloads"

    .line 16
    .line 17
    iget-object p0, p0, Lpgc;->k:Lwze;

    .line 18
    .line 19
    invoke-virtual {v0, v1, p0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0
.end method
