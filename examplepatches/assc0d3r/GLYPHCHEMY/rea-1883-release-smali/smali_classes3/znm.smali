.class public final Lznm;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Laaxm;

.field public static final b:Lznm;


# instance fields
.field public c:Laaxu;

.field public d:Laaxu;

.field public e:Laaxl;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lmkm;

    .line 2
    .line 3
    const/16 v1, 0x9

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lmkm;-><init>(I)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lznm;->a:Laaxm;

    .line 9
    .line 10
    new-instance v0, Lznm;

    .line 11
    .line 12
    invoke-direct {v0}, Lznm;-><init>()V

    .line 13
    .line 14
    .line 15
    sput-object v0, Lznm;->b:Lznm;

    .line 16
    .line 17
    const-class v1, Lznm;

    .line 18
    .line 19
    invoke-static {v1, v0}, Laaxe;->L(Ljava/lang/Class;Laaxe;)V

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method private constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Laaxe;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Laayr;->a:Laayr;

    .line 5
    .line 6
    iput-object v0, p0, Lznm;->c:Laaxu;

    .line 7
    .line 8
    iput-object v0, p0, Lznm;->d:Laaxu;

    .line 9
    .line 10
    sget-object v0, Laaxf;->a:Laaxf;

    .line 11
    .line 12
    iput-object v0, p0, Lznm;->e:Laaxl;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method protected final a(ILjava/lang/Object;)Ljava/lang/Object;
    .locals 4

    .line 1
    add-int/lit8 p1, p1, -0x1

    .line 2
    .line 3
    const/4 p0, 0x6

    .line 4
    const/4 p2, 0x5

    .line 5
    const/4 v0, 0x4

    .line 6
    const/4 v1, 0x3

    .line 7
    const/4 v2, 0x2

    .line 8
    if-eq p1, v2, :cond_4

    .line 9
    .line 10
    if-eq p1, v1, :cond_3

    .line 11
    .line 12
    if-eq p1, v0, :cond_2

    .line 13
    .line 14
    if-eq p1, p2, :cond_1

    .line 15
    .line 16
    if-eq p1, p0, :cond_0

    .line 17
    .line 18
    const/4 p0, 0x0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const-class p0, Lznm;

    .line 21
    .line 22
    invoke-static {p0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    goto :goto_0

    .line 27
    :cond_1
    sget-object p0, Lznm;->b:Lznm;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Lznm;->b:Lznm;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_3
    new-instance p0, Lznm;

    .line 39
    .line 40
    invoke-direct {p0}, Lznm;-><init>()V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_4
    new-array p0, p0, [Ljava/lang/Object;

    .line 45
    .line 46
    const-string p1, "c"

    .line 47
    .line 48
    const/4 v3, 0x0

    .line 49
    aput-object p1, p0, v3

    .line 50
    .line 51
    const-class p1, Lznk;

    .line 52
    .line 53
    const/4 v3, 0x1

    .line 54
    aput-object p1, p0, v3

    .line 55
    .line 56
    const-string p1, "d"

    .line 57
    .line 58
    aput-object p1, p0, v2

    .line 59
    .line 60
    const-class p1, Lznl;

    .line 61
    .line 62
    aput-object p1, p0, v1

    .line 63
    .line 64
    const-string p1, "e"

    .line 65
    .line 66
    aput-object p1, p0, v0

    .line 67
    .line 68
    sget-object p1, Lzih;->d:Laaxj;

    .line 69
    .line 70
    aput-object p1, p0, p2

    .line 71
    .line 72
    sget-object p1, Lznm;->b:Lznm;

    .line 73
    .line 74
    new-instance p2, Laays;

    .line 75
    .line 76
    const-string v0, "\u0004\u0003\u0000\u0000\u0001\u0003\u0003\u0000\u0003\u0000\u0001\u001b\u0002\u001b\u0003\u082c"

    .line 77
    .line 78
    invoke-direct {p2, p1, v0, p0}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    move-object p0, p2

    .line 82
    :goto_0
    return-object p0
.end method
