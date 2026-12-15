.class public final Labjh;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Labjh;

.field public static final g:Laegx;


# instance fields
.field public b:I

.field public c:Laaxu;

.field public d:Labjc;

.field public e:Laaxu;

.field public f:Z

.field private h:B


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Labjh;

    .line 2
    .line 3
    invoke-direct {v0}, Labjh;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Labjh;->a:Labjh;

    .line 7
    .line 8
    const-class v1, Labjh;

    .line 9
    .line 10
    invoke-static {v1, v0}, Laaxe;->L(Ljava/lang/Class;Laaxe;)V

    .line 11
    .line 12
    .line 13
    sget-object v1, Labjf;->a:Labjf;

    .line 14
    .line 15
    const v2, 0x47888

    .line 16
    .line 17
    .line 18
    sget-object v3, Laazq;->k:Laazq;

    .line 19
    .line 20
    invoke-static {v1, v0, v0, v2, v3}, Laaxe;->T(Laayi;Ljava/lang/Object;Laayi;ILaazq;)Laegx;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    sput-object v0, Labjh;->g:Laegx;

    .line 25
    .line 26
    return-void
.end method

.method private constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Laaxe;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    iput-byte v0, p0, Labjh;->h:B

    .line 6
    .line 7
    sget-object v0, Laayr;->a:Laayr;

    .line 8
    .line 9
    iput-object v0, p0, Labjh;->c:Laaxu;

    .line 10
    .line 11
    iput-object v0, p0, Labjh;->e:Laaxu;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method protected final a(ILjava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    add-int/lit8 p1, p1, -0x1

    .line 2
    .line 3
    if-eqz p1, :cond_6

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    const/4 v1, 0x0

    .line 7
    const/4 v2, 0x6

    .line 8
    const/4 v3, 0x5

    .line 9
    const/4 v4, 0x4

    .line 10
    const/4 v5, 0x3

    .line 11
    const/4 v6, 0x2

    .line 12
    if-eq p1, v6, :cond_5

    .line 13
    .line 14
    if-eq p1, v5, :cond_4

    .line 15
    .line 16
    const/4 v5, 0x0

    .line 17
    if-eq p1, v4, :cond_3

    .line 18
    .line 19
    if-eq p1, v3, :cond_2

    .line 20
    .line 21
    if-eq p1, v2, :cond_1

    .line 22
    .line 23
    if-nez p2, :cond_0

    .line 24
    .line 25
    move v0, v1

    .line 26
    :cond_0
    iput-byte v0, p0, Labjh;->h:B

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_1
    const-class p0, Labjh;

    .line 30
    .line 31
    invoke-static {p0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 32
    .line 33
    .line 34
    move-result-object v5

    .line 35
    goto :goto_0

    .line 36
    :cond_2
    sget-object v5, Labjh;->a:Labjh;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_3
    new-instance p0, Laawz;

    .line 40
    .line 41
    invoke-direct {p0, v5, v5}, Laawz;-><init>([B[C)V

    .line 42
    .line 43
    .line 44
    move-object v5, p0

    .line 45
    goto :goto_0

    .line 46
    :cond_4
    new-instance v5, Labjh;

    .line 47
    .line 48
    invoke-direct {v5}, Labjh;-><init>()V

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_5
    const/4 p0, 0x7

    .line 53
    new-array p0, p0, [Ljava/lang/Object;

    .line 54
    .line 55
    const-string p1, "b"

    .line 56
    .line 57
    aput-object p1, p0, v1

    .line 58
    .line 59
    const-string p1, "d"

    .line 60
    .line 61
    aput-object p1, p0, v0

    .line 62
    .line 63
    const-string p1, "e"

    .line 64
    .line 65
    aput-object p1, p0, v6

    .line 66
    .line 67
    const-class p1, Labjc;

    .line 68
    .line 69
    aput-object p1, p0, v5

    .line 70
    .line 71
    const-string p1, "c"

    .line 72
    .line 73
    aput-object p1, p0, v4

    .line 74
    .line 75
    const-class p1, Labja;

    .line 76
    .line 77
    aput-object p1, p0, v3

    .line 78
    .line 79
    const-string p1, "f"

    .line 80
    .line 81
    aput-object p1, p0, v2

    .line 82
    .line 83
    sget-object p1, Labjh;->a:Labjh;

    .line 84
    .line 85
    new-instance v5, Laays;

    .line 86
    .line 87
    const-string p2, "\u0001\u0004\u0000\u0001\u0002\u0014\u0004\u0000\u0002\u0001\u0002\u1009\u0000\u0004\u001b\t\u041b\u0014\u1007\u000b"

    .line 88
    .line 89
    invoke-direct {v5, p1, p2, p0}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    goto :goto_0

    .line 93
    :cond_6
    iget-byte p0, p0, Labjh;->h:B

    .line 94
    .line 95
    invoke-static {p0}, Ljava/lang/Byte;->valueOf(B)Ljava/lang/Byte;

    .line 96
    .line 97
    .line 98
    move-result-object v5

    .line 99
    :goto_0
    return-object v5
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Labjh;->e:Laaxu;

    .line 2
    .line 3
    invoke-interface {v0}, Laaxu;->c()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    invoke-static {v0}, Laaxe;->E(Laaxu;)Laaxu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iput-object v0, p0, Labjh;->e:Laaxu;

    .line 14
    .line 15
    :cond_0
    return-void
.end method
