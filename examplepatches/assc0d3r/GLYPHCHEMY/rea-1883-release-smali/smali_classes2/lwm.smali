.class public final Llwm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lugh;


# instance fields
.field private final a:Luey;

.field private final b:Ljava/lang/String;

.field private final c:Llxp;

.field private final d:[B

.field private final e:Lacjv;


# direct methods
.method public constructor <init>(Luey;Lacjv;Ljava/lang/String;Llxp;[B)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llwm;->a:Luey;

    .line 5
    .line 6
    iput-object p2, p0, Llwm;->e:Lacjv;

    .line 7
    .line 8
    iput-object p3, p0, Llwm;->b:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p4, p0, Llwm;->c:Llxp;

    .line 11
    .line 12
    iput-object p5, p0, Llwm;->d:[B

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a([B)Z
    .locals 7

    .line 1
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lzrm;->a:Lzrm;

    .line 6
    .line 7
    invoke-static {v1, p1, v0}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    check-cast p1, Lzrm;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 12
    .line 13
    iget-object v0, p0, Llwm;->e:Lacjv;

    .line 14
    .line 15
    iget-object v1, p1, Lzrm;->c:Lzqn;

    .line 16
    .line 17
    if-nez v1, :cond_0

    .line 18
    .line 19
    sget-object v1, Lzqn;->a:Lzqn;

    .line 20
    .line 21
    :cond_0
    move-object v3, v1

    .line 22
    new-instance v1, Lmbk;

    .line 23
    .line 24
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;

    .line 27
    .line 28
    iget-object v2, v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->b:Landroid/content/Context;

    .line 29
    .line 30
    iget-object v4, v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->c:Llug;

    .line 31
    .line 32
    iget-object v5, v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->d:Llty;

    .line 33
    .line 34
    sget-object v6, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->a:Luey;

    .line 35
    .line 36
    invoke-direct/range {v1 .. v6}, Lmbk;-><init>(Landroid/content/Context;Lzqn;Llug;Llty;Luey;)V

    .line 37
    .line 38
    .line 39
    iget-object v0, p0, Llwm;->b:Ljava/lang/String;

    .line 40
    .line 41
    iget-object v2, p0, Llwm;->c:Llxp;

    .line 42
    .line 43
    iget-object p0, p0, Llwm;->d:[B

    .line 44
    .line 45
    iget-boolean p1, p1, Lzrm;->b:Z

    .line 46
    .line 47
    invoke-virtual {v1, v0, v2, p0, p1}, Lmbk;->a(Ljava/lang/String;Llxp;[BZ)I

    .line 48
    .line 49
    .line 50
    move-result p0

    .line 51
    const/4 p1, 0x2

    .line 52
    if-eq p0, p1, :cond_1

    .line 53
    .line 54
    const/4 p0, 0x1

    .line 55
    goto :goto_0

    .line 56
    :cond_1
    const/4 p0, 0x0

    .line 57
    :goto_0
    return p0

    .line 58
    :catch_0
    move-exception v0

    .line 59
    move-object p1, v0

    .line 60
    iget-object p0, p0, Llwm;->a:Luey;

    .line 61
    .line 62
    const-string v0, "Cannot parse serialized TaskResultInfo."

    .line 63
    .line 64
    invoke-virtual {p0, p1, v0}, Luey;->f(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 68
    .line 69
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/Throwable;)V

    .line 70
    .line 71
    .line 72
    throw p0
.end method
