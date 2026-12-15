.class public final enum Leoy;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Leoy;

.field public static final enum b:Leoy;

.field public static final enum c:Leoy;

.field private static final synthetic d:[Leoy;


# instance fields
.field private final e:Ljava/lang/String;

.field private final f:I


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Leoy;

    .line 2
    .line 3
    const-string v1, "LORA"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "auxiliary_lora_file"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Leoy;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Leoy;->a:Leoy;

    .line 12
    .line 13
    const/4 v1, 0x3

    .line 14
    new-array v1, v1, [Leoy;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Leoy;

    .line 19
    .line 20
    const-string v2, "DRAFTER_LORA"

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    const-string v4, "auxiliary_drafter_lora_file"

    .line 24
    .line 25
    invoke-direct {v0, v2, v3, v4}, Leoy;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Leoy;->b:Leoy;

    .line 29
    .line 30
    aput-object v0, v1, v3

    .line 31
    .line 32
    new-instance v0, Leoy;

    .line 33
    .line 34
    const-string v2, "SESSION_STATE"

    .line 35
    .line 36
    const/4 v3, 0x2

    .line 37
    const-string v4, "auxiliary_session_state_file"

    .line 38
    .line 39
    invoke-direct {v0, v2, v3, v4}, Leoy;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Leoy;->c:Leoy;

    .line 43
    .line 44
    aput-object v0, v1, v3

    .line 45
    .line 46
    sput-object v1, Leoy;->d:[Leoy;

    .line 47
    .line 48
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Leoy;->e:Ljava/lang/String;

    .line 5
    .line 6
    const/high16 p1, 0x3200000

    .line 7
    .line 8
    iput p1, p0, Leoy;->f:I

    .line 9
    .line 10
    return-void
.end method

.method public static values()[Leoy;
    .locals 1

    .line 1
    sget-object v0, Leoy;->d:[Leoy;

    .line 2
    .line 3
    invoke-virtual {v0}, [Leoy;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Leoy;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a(Ljava/io/File;Landroid/os/Bundle;)V
    .locals 6

    .line 1
    const-string v0, "File "

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    :try_start_0
    invoke-virtual {p1}, Ljava/io/File;->length()J

    .line 6
    .line 7
    .line 8
    move-result-wide v1

    .line 9
    iget v3, p0, Leoy;->f:I

    .line 10
    .line 11
    int-to-long v4, v3

    .line 12
    cmp-long v1, v1, v4

    .line 13
    .line 14
    if-gtz v1, :cond_1

    .line 15
    .line 16
    iget-object p0, p0, Leoy;->e:Ljava/lang/String;

    .line 17
    .line 18
    const/high16 v0, 0x10000000

    .line 19
    .line 20
    invoke-static {p1, v0}, Landroid/os/ParcelFileDescriptor;->open(Ljava/io/File;I)Landroid/os/ParcelFileDescriptor;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    invoke-virtual {p2, p0, v0}, Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V

    .line 25
    .line 26
    .line 27
    :cond_0
    return-void

    .line 28
    :cond_1
    new-instance p0, Lwsr;

    .line 29
    .line 30
    invoke-virtual {p1}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p2

    .line 34
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    new-instance v2, Ljava/lang/StringBuilder;

    .line 39
    .line 40
    invoke-direct {v2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {v2, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 44
    .line 45
    .line 46
    const-string p2, " should be less than "

    .line 47
    .line 48
    invoke-virtual {v2, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 49
    .line 50
    .line 51
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 52
    .line 53
    .line 54
    const-string p2, " MB: "

    .line 55
    .line 56
    invoke-virtual {v2, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 57
    .line 58
    .line 59
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 60
    .line 61
    .line 62
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object p2

    .line 66
    invoke-direct {p0, p2}, Lwsr;-><init>(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    throw p0
    :try_end_0
    .catch Ljava/io/FileNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 70
    :catch_0
    move-exception p0

    .line 71
    new-instance p2, Lwsr;

    .line 72
    .line 73
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    const-string v0, "File not found or cannot open in READ-ONLY mode for "

    .line 78
    .line 79
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    invoke-direct {p2, p1, p0}, Lwsr;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 84
    .line 85
    .line 86
    throw p2
.end method
