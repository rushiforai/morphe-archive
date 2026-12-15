.class public final Lfxz;
.super Lfxw;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field private static volatile b:Lfxz;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/crank/nextwordpredictor/NwpModelManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfxz;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lfza;Lyce;)V
    .locals 1

    .line 1
    const-string v0, "NwpModelManager"

    .line 2
    .line 3
    invoke-direct {p0, v0, p1, p2}, Lfxw;-><init>(Ljava/lang/String;Lfza;Lyce;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public static a(Landroid/content/Context;)Lfxz;
    .locals 5

    .line 1
    sget-object v0, Lfxz;->b:Lfxz;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v1, Lfxz;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lfxz;->b:Lfxz;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    new-instance v0, Lfxz;

    .line 13
    .line 14
    sget v2, Lfyz;->a:I

    .line 15
    .line 16
    sget-object v2, Lfza;->b:Lnik;

    .line 17
    .line 18
    new-instance v3, Lfdr;

    .line 19
    .line 20
    const/16 v4, 0x9

    .line 21
    .line 22
    invoke-direct {v3, p0, v4}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v2, v3}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lfza;

    .line 30
    .line 31
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    iget-object v2, v2, Lnqa;->d:Lycf;

    .line 36
    .line 37
    invoke-direct {v0, p0, v2}, Lfxz;-><init>(Lfza;Lyce;)V

    .line 38
    .line 39
    .line 40
    sput-object v0, Lfxz;->b:Lfxz;

    .line 41
    .line 42
    :cond_0
    monitor-exit v1

    .line 43
    goto :goto_1

    .line 44
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 45
    throw p0

    .line 46
    :catchall_0
    move-exception p0

    .line 47
    goto :goto_0

    .line 48
    :cond_1
    :goto_1
    return-object v0
.end method


# virtual methods
.method protected final b()Lfzt;
    .locals 1

    .line 1
    new-instance p0, Lfzs;

    .line 2
    .line 3
    const-string v0, "next-word-predictor"

    .line 4
    .line 5
    invoke-direct {p0, v0}, Lfzs;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const/16 v0, 0x12c

    .line 9
    .line 10
    iput v0, p0, Lfzs;->e:I

    .line 11
    .line 12
    iput v0, p0, Lfzs;->f:I

    .line 13
    .line 14
    new-instance v0, Lfzt;

    .line 15
    .line 16
    invoke-direct {v0, p0}, Lfzt;-><init>(Lfzs;)V

    .line 17
    .line 18
    .line 19
    return-object v0
.end method

.method public final c()Lomh;
    .locals 0

    .line 1
    sget-object p0, Lfxj;->a:Lomh;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final d()Lomh;
    .locals 0

    .line 1
    sget-object p0, Lfxj;->an:Lomh;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final e()Lomh;
    .locals 0

    .line 1
    sget-object p0, Lfxj;->al:Lomh;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final f()Lomh;
    .locals 0

    .line 1
    sget-object p0, Lfxj;->am:Lomh;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final g()Luhx;
    .locals 0

    .line 1
    sget-object p0, Luhx;->e:Luhx;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final h()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "tflite-nwp"

    .line 2
    .line 3
    return-object p0
.end method

.method public final i()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "next-word-predictor"

    .line 2
    .line 3
    return-object p0
.end method
