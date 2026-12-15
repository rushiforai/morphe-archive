.class public final enum Lwjm;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lwjm;

.field public static final enum b:Lwjm;

.field public static final enum c:Lwjm;

.field public static final enum d:Lwjm;

.field private static final synthetic f:[Lwjm;


# instance fields
.field public final e:I


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lwjm;

    .line 2
    .line 3
    const-string v1, "HIDDEN"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Lwjm;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lwjm;->a:Lwjm;

    .line 10
    .line 11
    const/4 v1, 0x4

    .line 12
    new-array v1, v1, [Lwjm;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Lwjm;

    .line 17
    .line 18
    const-string v2, "ENTRY"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3, v3}, Lwjm;-><init>(Ljava/lang/String;II)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lwjm;->b:Lwjm;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Lwjm;

    .line 29
    .line 30
    const-string v2, "LOOP"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3, v3}, Lwjm;-><init>(Ljava/lang/String;II)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Lwjm;->c:Lwjm;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    new-instance v0, Lwjm;

    .line 41
    .line 42
    const-string v2, "EXIT"

    .line 43
    .line 44
    const/4 v3, 0x3

    .line 45
    invoke-direct {v0, v2, v3, v3}, Lwjm;-><init>(Ljava/lang/String;II)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Lwjm;->d:Lwjm;

    .line 49
    .line 50
    aput-object v0, v1, v3

    .line 51
    .line 52
    sput-object v1, Lwjm;->f:[Lwjm;

    .line 53
    .line 54
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 55
    .line 56
    .line 57
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 58
    .line 59
    sget-object v1, Lbbg;->c:Lbbg;

    .line 60
    .line 61
    new-instance v2, Lbbf;

    .line 62
    .line 63
    invoke-direct {v2, v0, v1}, Lbbr;-><init>(Ljava/lang/Object;Lbbh;)V

    .line 64
    .line 65
    .line 66
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lwjm;->e:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lwjm;
    .locals 1

    .line 1
    sget-object v0, Lwjm;->f:[Lwjm;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lwjm;

    .line 8
    .line 9
    return-object v0
.end method
