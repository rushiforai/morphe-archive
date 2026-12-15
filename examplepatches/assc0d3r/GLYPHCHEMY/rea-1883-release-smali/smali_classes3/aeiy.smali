.class public final Laeiy;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Laeiy;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Laeiy;

    .line 2
    .line 3
    invoke-direct {v0}, Laeiy;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Laeiy;->a:Laeiy;

    .line 7
    .line 8
    const-class v1, Laeiy;

    .line 9
    .line 10
    invoke-static {v1, v0}, Laaxe;->L(Ljava/lang/Class;Laaxe;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method private constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Laaxe;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object p0, Laayr;->a:Laayr;

    .line 5
    .line 6
    sget-object p0, Laaye;->a:Laaye;

    .line 7
    .line 8
    sget-object p0, Laawx;->a:Laawx;

    .line 9
    .line 10
    sget-object p0, Laavx;->a:Laavx;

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
    const/4 p0, 0x2

    .line 4
    const/4 p2, 0x0

    .line 5
    if-eq p1, p0, :cond_3

    .line 6
    .line 7
    const/4 p0, 0x3

    .line 8
    if-eq p1, p0, :cond_2

    .line 9
    .line 10
    const/4 p0, 0x4

    .line 11
    if-eq p1, p0, :cond_1

    .line 12
    .line 13
    const/4 p0, 0x5

    .line 14
    if-eq p1, p0, :cond_0

    .line 15
    .line 16
    const/4 p0, 0x6

    .line 17
    if-ne p1, p0, :cond_4

    .line 18
    .line 19
    const-class p0, Laeiy;

    .line 20
    .line 21
    invoke-static {p0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 22
    .line 23
    .line 24
    move-result-object p2

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    sget-object p2, Laeiy;->a:Laeiy;

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_1
    new-instance p2, Laawz;

    .line 30
    .line 31
    sget-object p0, Laeiy;->a:Laeiy;

    .line 32
    .line 33
    invoke-direct {p2, p0}, Laawz;-><init>(Laaxe;)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_2
    new-instance p2, Laeiy;

    .line 38
    .line 39
    invoke-direct {p2}, Laeiy;-><init>()V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_3
    sget-object p0, Laeiy;->a:Laeiy;

    .line 44
    .line 45
    new-instance p1, Laays;

    .line 46
    .line 47
    const-string v0, "\u0000\u0000"

    .line 48
    .line 49
    invoke-direct {p1, p0, v0, p2}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    move-object p2, p1

    .line 53
    :cond_4
    :goto_0
    return-object p2
.end method
