.class public final enum Ljox;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lgym;


# static fields
.field public static final enum a:Ljox;

.field public static final enum b:Ljox;

.field private static final synthetic c:[Ljox;


# instance fields
.field private final d:I


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Ljox;

    .line 2
    .line 3
    const-string v1, "PERMISSION_OVERLAY_SHOWN"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    invoke-direct {v0, v1, v2, v3}, Ljox;-><init>(Ljava/lang/String;II)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Ljox;->a:Ljox;

    .line 11
    .line 12
    const/4 v1, 0x2

    .line 13
    new-array v4, v1, [Ljox;

    .line 14
    .line 15
    aput-object v0, v4, v2

    .line 16
    .line 17
    new-instance v0, Ljox;

    .line 18
    .line 19
    const-string v2, "GRANT_BUTTON_CLICKED_AND_DIALOG_SHOWN"

    .line 20
    .line 21
    invoke-direct {v0, v2, v3, v1}, Ljox;-><init>(Ljava/lang/String;II)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Ljox;->b:Ljox;

    .line 25
    .line 26
    aput-object v0, v4, v3

    .line 27
    .line 28
    sput-object v4, Ljox;->c:[Ljox;

    .line 29
    .line 30
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Ljox;->d:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Ljox;
    .locals 1

    .line 1
    sget-object v0, Ljox;->c:[Ljox;

    .line 2
    .line 3
    invoke-virtual {v0}, [Ljox;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Ljox;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Ljox;->d:I

    .line 2
    .line 3
    return p0
.end method
