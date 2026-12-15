.class public final enum Lhbj;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lhbj;

.field private static final synthetic b:[Lhbj;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lhbj;

    .line 2
    .line 3
    invoke-direct {v0}, Lhbj;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lhbj;->a:Lhbj;

    .line 7
    .line 8
    const/4 v1, 0x1

    .line 9
    new-array v1, v1, [Lhbj;

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    aput-object v0, v1, v2

    .line 13
    .line 14
    sput-object v1, Lhbj;->b:[Lhbj;

    .line 15
    .line 16
    return-void
.end method

.method private constructor <init>()V
    .locals 2

    .line 1
    const-string v0, "STICKER"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {p0, v0, v1}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public static values()[Lhbj;
    .locals 1

    .line 1
    sget-object v0, Lhbj;->b:[Lhbj;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lhbj;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lhbj;

    .line 8
    .line 9
    return-object v0
.end method
