.class public final enum Lj$/nio/file/StandardCopyOption;
.super Ljava/lang/Enum;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Lj$/nio/file/CopyOption;


# annotations
.annotation system Ldalvik/annotation/Signature;
    value = {
        "Ljava/lang/Enum<",
        "Lj$/nio/file/StandardCopyOption;",
        ">;",
        "Lj$/nio/file/CopyOption;"
    }
.end annotation


# static fields
.field public static final enum ATOMIC_MOVE:Lj$/nio/file/StandardCopyOption;

.field public static final enum COPY_ATTRIBUTES:Lj$/nio/file/StandardCopyOption;

.field public static final enum REPLACE_EXISTING:Lj$/nio/file/StandardCopyOption;

.field public static final synthetic a:[Lj$/nio/file/StandardCopyOption;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lj$/nio/file/StandardCopyOption;

    .line 2
    .line 3
    const-string v1, "REPLACE_EXISTING"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lj$/nio/file/StandardCopyOption;->REPLACE_EXISTING:Lj$/nio/file/StandardCopyOption;

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    new-array v1, v1, [Lj$/nio/file/StandardCopyOption;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Lj$/nio/file/StandardCopyOption;

    .line 17
    .line 18
    const-string v2, "COPY_ATTRIBUTES"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lj$/nio/file/StandardCopyOption;->COPY_ATTRIBUTES:Lj$/nio/file/StandardCopyOption;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Lj$/nio/file/StandardCopyOption;

    .line 29
    .line 30
    const-string v2, "ATOMIC_MOVE"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Lj$/nio/file/StandardCopyOption;->ATOMIC_MOVE:Lj$/nio/file/StandardCopyOption;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    sput-object v1, Lj$/nio/file/StandardCopyOption;->a:[Lj$/nio/file/StandardCopyOption;

    .line 41
    .line 42
    return-void
.end method

.method public static valueOf(Ljava/lang/String;)Lj$/nio/file/StandardCopyOption;
    .locals 1

    .line 1
    const-class v0, Lj$/nio/file/StandardCopyOption;

    .line 2
    .line 3
    invoke-static {v0, p0}, Ljava/lang/Enum;->valueOf(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/Enum;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lj$/nio/file/StandardCopyOption;

    .line 8
    .line 9
    return-object p0
.end method

.method public static values()[Lj$/nio/file/StandardCopyOption;
    .locals 1

    .line 1
    sget-object v0, Lj$/nio/file/StandardCopyOption;->a:[Lj$/nio/file/StandardCopyOption;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lj$/nio/file/StandardCopyOption;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lj$/nio/file/StandardCopyOption;

    .line 8
    .line 9
    return-object v0
.end method
