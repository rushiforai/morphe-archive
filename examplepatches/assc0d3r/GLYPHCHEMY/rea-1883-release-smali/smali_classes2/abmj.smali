.class public final Labmj;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Labmj;

.field public static final d:Laegx;


# instance fields
.field public b:Ljava/lang/String;

.field public c:Ljava/lang/String;

.field private e:I


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Labmj;

    .line 2
    .line 3
    invoke-direct {v0}, Labmj;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Labmj;->a:Labmj;

    .line 7
    .line 8
    const-class v1, Labmj;

    .line 9
    .line 10
    invoke-static {v1, v0}, Laaxe;->L(Ljava/lang/Class;Laaxe;)V

    .line 11
    .line 12
    .line 13
    sget-object v1, Labjg;->a:Labjg;

    .line 14
    .line 15
    const v2, 0xa406952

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
    sput-object v0, Labmj;->d:Laegx;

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
    const-string v0, ""

    .line 5
    .line 6
    iput-object v0, p0, Labmj;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object v0, p0, Labmj;->c:Ljava/lang/String;

    .line 9
    .line 10
    sget-object p0, Laayr;->a:Laayr;

    .line 11
    .line 12
    sget-object p0, Laaxf;->a:Laaxf;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method protected final a(ILjava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    add-int/lit8 p1, p1, -0x1

    .line 2
    .line 3
    const/4 p0, 0x3

    .line 4
    const/4 p2, 0x2

    .line 5
    if-eq p1, p2, :cond_4

    .line 6
    .line 7
    if-eq p1, p0, :cond_3

    .line 8
    .line 9
    const/4 p0, 0x4

    .line 10
    if-eq p1, p0, :cond_2

    .line 11
    .line 12
    const/4 p0, 0x5

    .line 13
    if-eq p1, p0, :cond_1

    .line 14
    .line 15
    const/4 p0, 0x6

    .line 16
    if-eq p1, p0, :cond_0

    .line 17
    .line 18
    const/4 p0, 0x0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const-class p0, Labmj;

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
    sget-object p0, Labmj;->a:Labmj;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Labmj;->a:Labmj;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_3
    new-instance p0, Labmj;

    .line 39
    .line 40
    invoke-direct {p0}, Labmj;-><init>()V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_4
    new-array p0, p0, [Ljava/lang/Object;

    .line 45
    .line 46
    const-string p1, "e"

    .line 47
    .line 48
    const/4 v0, 0x0

    .line 49
    aput-object p1, p0, v0

    .line 50
    .line 51
    const-string p1, "b"

    .line 52
    .line 53
    const/4 v0, 0x1

    .line 54
    aput-object p1, p0, v0

    .line 55
    .line 56
    const-string p1, "c"

    .line 57
    .line 58
    aput-object p1, p0, p2

    .line 59
    .line 60
    sget-object p1, Labmj;->a:Labmj;

    .line 61
    .line 62
    new-instance p2, Laays;

    .line 63
    .line 64
    const-string v0, "\u0004\u0002\u0000\u0001\u0002\u0004\u0002\u0000\u0000\u0000\u0002\u1008\u0001\u0004\u1008\u0003"

    .line 65
    .line 66
    invoke-direct {p2, p1, v0, p0}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    move-object p0, p2

    .line 70
    :goto_0
    return-object p0
.end method
