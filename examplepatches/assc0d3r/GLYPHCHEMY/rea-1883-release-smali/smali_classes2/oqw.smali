.class public final enum Loqw;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Loqw;

.field public static final enum b:Loqw;

.field public static final enum c:Loqw;

.field public static final enum d:Loqw;

.field public static final synthetic e:Lacwt;

.field private static final synthetic i:[Loqw;


# instance fields
.field public final f:Lqdz;

.field public final g:Lxqw;

.field public final h:I


# direct methods
.method static constructor <clinit>()V
    .locals 8

    .line 1
    new-instance v0, Loqw;

    .line 2
    .line 3
    sget-object v3, Lqdz;->e:Lqdz;

    .line 4
    .line 5
    sget-object v4, Lxqw;->b:Lxqw;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    const/16 v5, 0x15

    .line 9
    .line 10
    const-string v1, "LEFT"

    .line 11
    .line 12
    invoke-direct/range {v0 .. v5}, Loqw;-><init>(Ljava/lang/String;ILqdz;Lxqw;I)V

    .line 13
    .line 14
    .line 15
    sput-object v0, Loqw;->a:Loqw;

    .line 16
    .line 17
    const/4 v1, 0x4

    .line 18
    new-array v1, v1, [Loqw;

    .line 19
    .line 20
    aput-object v0, v1, v2

    .line 21
    .line 22
    new-instance v2, Loqw;

    .line 23
    .line 24
    sget-object v5, Lqdz;->f:Lqdz;

    .line 25
    .line 26
    sget-object v6, Lxqw;->c:Lxqw;

    .line 27
    .line 28
    const/4 v4, 0x1

    .line 29
    const/16 v7, 0x16

    .line 30
    .line 31
    const-string v3, "RIGHT"

    .line 32
    .line 33
    invoke-direct/range {v2 .. v7}, Loqw;-><init>(Ljava/lang/String;ILqdz;Lxqw;I)V

    .line 34
    .line 35
    .line 36
    sput-object v2, Loqw;->b:Loqw;

    .line 37
    .line 38
    const/4 v0, 0x1

    .line 39
    aput-object v2, v1, v0

    .line 40
    .line 41
    new-instance v2, Loqw;

    .line 42
    .line 43
    sget-object v5, Lqdz;->c:Lqdz;

    .line 44
    .line 45
    sget-object v6, Lxqw;->d:Lxqw;

    .line 46
    .line 47
    const/4 v4, 0x2

    .line 48
    const/16 v7, 0x13

    .line 49
    .line 50
    const-string v3, "UP"

    .line 51
    .line 52
    invoke-direct/range {v2 .. v7}, Loqw;-><init>(Ljava/lang/String;ILqdz;Lxqw;I)V

    .line 53
    .line 54
    .line 55
    sput-object v2, Loqw;->c:Loqw;

    .line 56
    .line 57
    const/4 v0, 0x2

    .line 58
    aput-object v2, v1, v0

    .line 59
    .line 60
    new-instance v2, Loqw;

    .line 61
    .line 62
    sget-object v5, Lqdz;->d:Lqdz;

    .line 63
    .line 64
    sget-object v6, Lxqw;->e:Lxqw;

    .line 65
    .line 66
    const/4 v4, 0x3

    .line 67
    const/16 v7, 0x14

    .line 68
    .line 69
    const-string v3, "DOWN"

    .line 70
    .line 71
    invoke-direct/range {v2 .. v7}, Loqw;-><init>(Ljava/lang/String;ILqdz;Lxqw;I)V

    .line 72
    .line 73
    .line 74
    sput-object v2, Loqw;->d:Loqw;

    .line 75
    .line 76
    const/4 v0, 0x3

    .line 77
    aput-object v2, v1, v0

    .line 78
    .line 79
    sput-object v1, Loqw;->i:[Loqw;

    .line 80
    .line 81
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    sput-object v0, Loqw;->e:Lacwt;

    .line 86
    .line 87
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILqdz;Lxqw;I)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Loqw;->f:Lqdz;

    .line 5
    .line 6
    iput-object p4, p0, Loqw;->g:Lxqw;

    .line 7
    .line 8
    iput p5, p0, Loqw;->h:I

    .line 9
    .line 10
    return-void
.end method

.method public static values()[Loqw;
    .locals 1

    .line 1
    sget-object v0, Loqw;->i:[Loqw;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Loqw;

    .line 8
    .line 9
    return-object v0
.end method
