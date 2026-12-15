.class public final enum Lgpk;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lgpk;

.field public static final enum b:Lgpk;

.field public static final enum c:Lgpk;

.field public static final enum d:Lgpk;

.field private static final synthetic f:[Lgpk;


# instance fields
.field public final e:I


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lgpk;

    .line 2
    .line 3
    const-string v1, "CATEGORIES_COLLAPSED"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Lgpk;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lgpk;->a:Lgpk;

    .line 10
    .line 11
    const/4 v1, 0x4

    .line 12
    new-array v1, v1, [Lgpk;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Lgpk;

    .line 17
    .line 18
    const-string v2, "CATEGORIES_EXPANDED"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3, v3}, Lgpk;-><init>(Ljava/lang/String;II)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lgpk;->b:Lgpk;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Lgpk;

    .line 29
    .line 30
    const-string v2, "SEARCH_RESULT"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3, v3}, Lgpk;-><init>(Ljava/lang/String;II)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Lgpk;->c:Lgpk;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    new-instance v0, Lgpk;

    .line 41
    .line 42
    const-string v2, "REPORT_CONTENT_STATE"

    .line 43
    .line 44
    const/4 v3, 0x3

    .line 45
    invoke-direct {v0, v2, v3, v3}, Lgpk;-><init>(Ljava/lang/String;II)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Lgpk;->d:Lgpk;

    .line 49
    .line 50
    aput-object v0, v1, v3

    .line 51
    .line 52
    sput-object v1, Lgpk;->f:[Lgpk;

    .line 53
    .line 54
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lgpk;->e:I

    .line 5
    .line 6
    return-void
.end method

.method public static a(Lqzm;Ljava/lang/String;)Lgpk;
    .locals 2

    .line 1
    sget-object v0, Lgpk;->a:Lgpk;

    .line 2
    .line 3
    iget v1, v0, Lgpk;->e:I

    .line 4
    .line 5
    invoke-virtual {p0, p1, v1}, Lcgm;->b(Ljava/lang/String;I)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    const/4 p1, 0x1

    .line 10
    if-eq p0, p1, :cond_1

    .line 11
    .line 12
    const/4 p1, 0x2

    .line 13
    if-eq p0, p1, :cond_0

    .line 14
    .line 15
    const/4 p1, 0x3

    .line 16
    if-ne p0, p1, :cond_2

    .line 17
    .line 18
    sget-object v0, Lgpk;->d:Lgpk;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    sget-object v0, Lgpk;->c:Lgpk;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    sget-object v0, Lgpk;->b:Lgpk;

    .line 25
    .line 26
    :cond_2
    :goto_0
    return-object v0
.end method

.method public static values()[Lgpk;
    .locals 1

    .line 1
    sget-object v0, Lgpk;->f:[Lgpk;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lgpk;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lgpk;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final b()I
    .locals 1

    .line 1
    iget p0, p0, Lgpk;->e:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-ne p0, v0, :cond_1

    .line 7
    .line 8
    const/4 v0, 0x2

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 v0, 0x3

    .line 11
    :cond_1
    :goto_0
    return v0
.end method
