.class public final enum Lovh;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lovh;

.field public static final enum b:Lovh;

.field public static final enum c:Lovh;

.field public static final enum d:Lovh;

.field private static final synthetic f:[Lovh;


# instance fields
.field public final e:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lovh;

    .line 2
    .line 3
    const-string v1, "WRITING_TOOLS_PREDEFINED_STYLES"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "writing_tools.predefined_styles_%s.bin"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lovh;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lovh;->a:Lovh;

    .line 12
    .line 13
    const/4 v1, 0x4

    .line 14
    new-array v1, v1, [Lovh;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Lovh;

    .line 19
    .line 20
    const-string v2, "WRITING_TOOLS_OPEN_PROMPT"

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    const-string v4, "writing_tools.prompt_%s.en.txt"

    .line 24
    .line 25
    invoke-direct {v0, v2, v3, v4}, Lovh;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Lovh;->b:Lovh;

    .line 29
    .line 30
    aput-object v0, v1, v3

    .line 31
    .line 32
    new-instance v0, Lovh;

    .line 33
    .line 34
    const-string v2, "WRITING_TOOLS_SMART_REPLY"

    .line 35
    .line 36
    const/4 v3, 0x2

    .line 37
    const-string v4, "writing_tools.smart_reply_prompt_%s.en.txt"

    .line 38
    .line 39
    invoke-direct {v0, v2, v3, v4}, Lovh;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Lovh;->c:Lovh;

    .line 43
    .line 44
    aput-object v0, v1, v3

    .line 45
    .line 46
    new-instance v0, Lovh;

    .line 47
    .line 48
    const-string v2, "WRITING_TOOLS_SMART_REPLY_SELF_REPLY"

    .line 49
    .line 50
    const/4 v3, 0x3

    .line 51
    const-string v4, "writing_tools.smart_reply_self_reply_prompt_%s.en.txt"

    .line 52
    .line 53
    invoke-direct {v0, v2, v3, v4}, Lovh;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 54
    .line 55
    .line 56
    sput-object v0, Lovh;->d:Lovh;

    .line 57
    .line 58
    aput-object v0, v1, v3

    .line 59
    .line 60
    sput-object v1, Lovh;->f:[Lovh;

    .line 61
    .line 62
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lovh;->e:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lovh;
    .locals 1

    .line 1
    sget-object v0, Lovh;->f:[Lovh;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lovh;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lovh;

    .line 8
    .line 9
    return-object v0
.end method
