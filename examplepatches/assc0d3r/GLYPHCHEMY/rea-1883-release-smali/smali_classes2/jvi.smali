.class public final Ljvi;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Ljava/lang/Runnable;

.field public static final b:Ljava/lang/Object;

.field static final c:Ljava/lang/Object;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Ljuo;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Ljuo;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Ljvi;->a:Ljava/lang/Runnable;

    .line 8
    .line 9
    new-instance v0, Ljava/lang/Object;

    .line 10
    .line 11
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    sput-object v0, Ljvi;->b:Ljava/lang/Object;

    .line 15
    .line 16
    new-instance v0, Ljava/lang/Object;

    .line 17
    .line 18
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 19
    .line 20
    .line 21
    sput-object v0, Ljvi;->c:Ljava/lang/Object;

    .line 22
    .line 23
    return-void
.end method

.method public static a(Landroid/view/View;)I
    .locals 1

    .line 1
    invoke-static {}, Lphf;->d()Lskw;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0}, Lskw;->a()I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {p0}, Landroid/view/View;->getLayoutDirection()I

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    :goto_0
    const/4 v0, 0x1

    .line 17
    if-ne p0, v0, :cond_1

    .line 18
    .line 19
    const/4 p0, 0x4

    .line 20
    goto :goto_1

    .line 21
    :cond_1
    const/4 p0, 0x3

    .line 22
    :goto_1
    return p0
.end method

.method public static varargs b(Landroid/view/View;[Landroid/widget/TextView;)V
    .locals 2

    .line 1
    invoke-static {p0}, Ljvi;->a(Landroid/view/View;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x0

    .line 6
    :goto_0
    array-length v1, p1

    .line 7
    if-ge v0, v1, :cond_0

    .line 8
    .line 9
    aget-object v1, p1, v0

    .line 10
    .line 11
    invoke-virtual {v1, p0}, Landroid/widget/TextView;->setTextDirection(I)V

    .line 12
    .line 13
    .line 14
    add-int/lit8 v0, v0, 0x1

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    return-void
.end method

.method public static c(Lmg;ZLjava/util/function/BiConsumer;)Lrfc;
    .locals 2

    .line 1
    new-instance v0, Lpqu;

    .line 2
    .line 3
    invoke-direct {v0}, Lpqu;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, -0x1

    .line 7
    invoke-virtual {v0, v1}, Lpqu;->d(I)V

    .line 8
    .line 9
    .line 10
    new-instance v1, Ljuq;

    .line 11
    .line 12
    invoke-direct {v1, p0, p1, p2}, Ljuq;-><init>(Lmg;ZLjava/util/function/BiConsumer;)V

    .line 13
    .line 14
    .line 15
    const p0, 0x7f0e079b

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0, p0, v1}, Lpqu;->f(ILwqz;)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {v0}, Lpqu;->b()Lrfc;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0
.end method

.method static d(Landroid/content/Context;Ldis;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Lrfc;
    .locals 2

    .line 1
    new-instance v0, Lpqu;

    .line 2
    .line 3
    invoke-direct {v0}, Lpqu;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Ljur;

    .line 7
    .line 8
    invoke-direct {v1, p0, p1, p2, p3}, Ljur;-><init>(Landroid/content/Context;Ldis;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)V

    .line 9
    .line 10
    .line 11
    const p0, 0x7f0e0792

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0, p0, v1}, Lpqu;->f(ILwqz;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0}, Lpqu;->b()Lrfc;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method static e(Ldis;Ljava/util/function/BiConsumer;Ljava/lang/Runnable;)Lrfc;
    .locals 4

    .line 1
    new-instance v0, Lpqu;

    .line 2
    .line 3
    invoke-direct {v0}, Lpqu;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, -0x1

    .line 7
    invoke-virtual {v0, v1}, Lpqu;->d(I)V

    .line 8
    .line 9
    .line 10
    new-instance v1, Ljtz;

    .line 11
    .line 12
    const/4 v2, 0x6

    .line 13
    invoke-direct {v1, v2}, Ljtz;-><init>(I)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0, v1}, Lpqu;->g(Lwqz;)V

    .line 17
    .line 18
    .line 19
    sget-object v1, Ljsv;->a:Ljsv;

    .line 20
    .line 21
    new-instance v2, Ljut;

    .line 22
    .line 23
    invoke-direct {v2, p1}, Ljut;-><init>(Ljava/util/function/BiConsumer;)V

    .line 24
    .line 25
    .line 26
    const v3, 0x7f0e05e7

    .line 27
    .line 28
    .line 29
    invoke-virtual {v0, v1, v3, v2}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 30
    .line 31
    .line 32
    sget-object v1, Ljsv;->b:Ljsv;

    .line 33
    .line 34
    new-instance v2, Ljuu;

    .line 35
    .line 36
    invoke-direct {v2, p1}, Ljuu;-><init>(Ljava/util/function/BiConsumer;)V

    .line 37
    .line 38
    .line 39
    const v3, 0x7f0e079a

    .line 40
    .line 41
    .line 42
    invoke-virtual {v0, v1, v3, v2}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 43
    .line 44
    .line 45
    sget-object v1, Ljsv;->c:Ljsv;

    .line 46
    .line 47
    new-instance v2, Ljuv;

    .line 48
    .line 49
    invoke-direct {v2, p0, p1, p2}, Ljuv;-><init>(Ldis;Ljava/util/function/BiConsumer;Ljava/lang/Runnable;)V

    .line 50
    .line 51
    .line 52
    const p0, 0x7f0e0799

    .line 53
    .line 54
    .line 55
    invoke-virtual {v0, v1, p0, v2}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v0}, Lpqu;->b()Lrfc;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    return-object p0
.end method
