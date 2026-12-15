.class public final enum Lrpk;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lrpk;

.field public static final enum b:Lrpk;

.field public static final enum c:Lrpk;

.field public static final enum d:Lrpk;

.field public static final enum e:Lrpk;

.field public static final f:Lwrg;

.field private static final synthetic h:[Lrpk;


# instance fields
.field public final g:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lrpk;

    .line 2
    .line 3
    const-string v1, "GIF"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "gif"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lrpk;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lrpk;->a:Lrpk;

    .line 12
    .line 13
    const/4 v1, 0x5

    .line 14
    new-array v1, v1, [Lrpk;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Lrpk;

    .line 19
    .line 20
    const-string v2, "GIF_TRANSPARENT"

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    const-string v4, "gif_transparent"

    .line 24
    .line 25
    invoke-direct {v0, v2, v3, v4}, Lrpk;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Lrpk;->b:Lrpk;

    .line 29
    .line 30
    aput-object v0, v1, v3

    .line 31
    .line 32
    new-instance v0, Lrpk;

    .line 33
    .line 34
    const-string v2, "GIF_TINY"

    .line 35
    .line 36
    const/4 v3, 0x2

    .line 37
    const-string v4, "tinygif"

    .line 38
    .line 39
    invoke-direct {v0, v2, v3, v4}, Lrpk;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Lrpk;->c:Lrpk;

    .line 43
    .line 44
    aput-object v0, v1, v3

    .line 45
    .line 46
    new-instance v0, Lrpk;

    .line 47
    .line 48
    const-string v2, "GIF_TINY_TRANSPARENT"

    .line 49
    .line 50
    const/4 v3, 0x3

    .line 51
    const-string v4, "tinygif_transparent"

    .line 52
    .line 53
    invoke-direct {v0, v2, v3, v4}, Lrpk;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 54
    .line 55
    .line 56
    sput-object v0, Lrpk;->d:Lrpk;

    .line 57
    .line 58
    aput-object v0, v1, v3

    .line 59
    .line 60
    new-instance v0, Lrpk;

    .line 61
    .line 62
    const-string v2, "PNG_TRANSPARENT"

    .line 63
    .line 64
    const/4 v3, 0x4

    .line 65
    const-string v4, "png_transparent"

    .line 66
    .line 67
    invoke-direct {v0, v2, v3, v4}, Lrpk;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 68
    .line 69
    .line 70
    sput-object v0, Lrpk;->e:Lrpk;

    .line 71
    .line 72
    aput-object v0, v1, v3

    .line 73
    .line 74
    sput-object v1, Lrpk;->h:[Lrpk;

    .line 75
    .line 76
    const/16 v0, 0x2c

    .line 77
    .line 78
    invoke-static {v0}, Lwrg;->d(C)Lwrg;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    sput-object v0, Lrpk;->f:Lwrg;

    .line 83
    .line 84
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lrpk;->g:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lrpk;
    .locals 1

    .line 1
    sget-object v0, Lrpk;->h:[Lrpk;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lrpk;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lrpk;

    .line 8
    .line 9
    return-object v0
.end method
