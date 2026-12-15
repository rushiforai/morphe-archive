.class public final Labje;
.super Laaxc;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Labje;

.field public static final b:Laegx;


# instance fields
.field private c:B


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Labje;

    .line 2
    .line 3
    invoke-direct {v0}, Labje;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Labje;->a:Labje;

    .line 7
    .line 8
    const-class v1, Labje;

    .line 9
    .line 10
    invoke-static {v1, v0}, Laaxe;->L(Ljava/lang/Class;Laaxe;)V

    .line 11
    .line 12
    .line 13
    sget-object v1, Labjf;->a:Labjf;

    .line 14
    .line 15
    const v2, 0x2cea1e4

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
    sput-object v0, Labje;->b:Laegx;

    .line 25
    .line 26
    return-void
.end method

.method private constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Laaxc;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    iput-byte v0, p0, Labje;->c:B

    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method protected final a(ILjava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    add-int/lit8 p1, p1, -0x1

    .line 2
    .line 3
    if-eqz p1, :cond_6

    .line 4
    .line 5
    const/4 v0, 0x2

    .line 6
    const/4 v1, 0x0

    .line 7
    if-eq p1, v0, :cond_5

    .line 8
    .line 9
    const/4 v0, 0x3

    .line 10
    if-eq p1, v0, :cond_4

    .line 11
    .line 12
    const/4 v0, 0x4

    .line 13
    if-eq p1, v0, :cond_3

    .line 14
    .line 15
    const/4 v0, 0x5

    .line 16
    if-eq p1, v0, :cond_2

    .line 17
    .line 18
    const/4 v0, 0x6

    .line 19
    if-eq p1, v0, :cond_1

    .line 20
    .line 21
    if-nez p2, :cond_0

    .line 22
    .line 23
    const/4 p1, 0x0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const/4 p1, 0x1

    .line 26
    :goto_0
    iput-byte p1, p0, Labje;->c:B

    .line 27
    .line 28
    goto :goto_1

    .line 29
    :cond_1
    const-class p0, Labje;

    .line 30
    .line 31
    invoke-static {p0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    goto :goto_1

    .line 36
    :cond_2
    sget-object v1, Labje;->a:Labje;

    .line 37
    .line 38
    goto :goto_1

    .line 39
    :cond_3
    new-instance v1, Laaxb;

    .line 40
    .line 41
    sget-object p0, Labje;->a:Labje;

    .line 42
    .line 43
    invoke-direct {v1, p0}, Laaxb;-><init>(Laaxc;)V

    .line 44
    .line 45
    .line 46
    goto :goto_1

    .line 47
    :cond_4
    new-instance v1, Labje;

    .line 48
    .line 49
    invoke-direct {v1}, Labje;-><init>()V

    .line 50
    .line 51
    .line 52
    goto :goto_1

    .line 53
    :cond_5
    sget-object p0, Labje;->a:Labje;

    .line 54
    .line 55
    new-instance p1, Laays;

    .line 56
    .line 57
    const-string p2, "\u0001\u0000"

    .line 58
    .line 59
    invoke-direct {p1, p0, p2, v1}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    move-object v1, p1

    .line 63
    goto :goto_1

    .line 64
    :cond_6
    iget-byte p0, p0, Labje;->c:B

    .line 65
    .line 66
    invoke-static {p0}, Ljava/lang/Byte;->valueOf(B)Ljava/lang/Byte;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    :goto_1
    return-object v1
.end method
