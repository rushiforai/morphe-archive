.class public final enum Lhpf;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lhpf;

.field public static final enum b:Lhpf;

.field public static final enum c:Lhpf;

.field public static final enum d:Lhpf;

.field private static final synthetic i:[Lhpf;


# instance fields
.field final e:Ljava/lang/String;

.field final f:I

.field final g:I

.field final h:I


# direct methods
.method static constructor <clinit>()V
    .locals 9

    .line 1
    new-instance v0, Lhpf;

    .line 2
    .line 3
    const v5, 0x7f0e0159

    .line 4
    .line 5
    .line 6
    const v6, 0x7f0806ec

    .line 7
    .line 8
    .line 9
    const-string v1, "FIX_IT"

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    const-string v3, "Fix It"

    .line 13
    .line 14
    const v4, 0x7f140532

    .line 15
    .line 16
    .line 17
    invoke-direct/range {v0 .. v6}, Lhpf;-><init>(Ljava/lang/String;ILjava/lang/String;III)V

    .line 18
    .line 19
    .line 20
    sput-object v0, Lhpf;->a:Lhpf;

    .line 21
    .line 22
    iget v5, v0, Lhpf;->f:I

    .line 23
    .line 24
    iget v6, v0, Lhpf;->g:I

    .line 25
    .line 26
    iget v7, v0, Lhpf;->h:I

    .line 27
    .line 28
    const/4 v1, 0x4

    .line 29
    new-array v8, v1, [Lhpf;

    .line 30
    .line 31
    const/4 v1, 0x0

    .line 32
    aput-object v0, v8, v1

    .line 33
    .line 34
    new-instance v1, Lhpf;

    .line 35
    .line 36
    const-string v2, "FIX_IT_CANDIDATE"

    .line 37
    .line 38
    const/4 v3, 0x1

    .line 39
    const-string v4, "Fix It Candidate"

    .line 40
    .line 41
    invoke-direct/range {v1 .. v7}, Lhpf;-><init>(Ljava/lang/String;ILjava/lang/String;III)V

    .line 42
    .line 43
    .line 44
    sput-object v1, Lhpf;->b:Lhpf;

    .line 45
    .line 46
    const/4 v0, 0x1

    .line 47
    aput-object v1, v8, v0

    .line 48
    .line 49
    new-instance v0, Lhpf;

    .line 50
    .line 51
    const v5, 0x7f0e0159

    .line 52
    .line 53
    .line 54
    const v6, 0x7f0806ec

    .line 55
    .line 56
    .line 57
    const-string v1, "MORE_FIXES"

    .line 58
    .line 59
    const/4 v2, 0x2

    .line 60
    const-string v3, "More Fixes"

    .line 61
    .line 62
    const v4, 0x7f140533

    .line 63
    .line 64
    .line 65
    invoke-direct/range {v0 .. v6}, Lhpf;-><init>(Ljava/lang/String;ILjava/lang/String;III)V

    .line 66
    .line 67
    .line 68
    sput-object v0, Lhpf;->c:Lhpf;

    .line 69
    .line 70
    const/4 v1, 0x2

    .line 71
    aput-object v0, v8, v1

    .line 72
    .line 73
    new-instance v0, Lhpf;

    .line 74
    .line 75
    const v5, 0x7f0e0158

    .line 76
    .line 77
    .line 78
    const v6, 0x7f0806f4

    .line 79
    .line 80
    .line 81
    const-string v1, "UNDO"

    .line 82
    .line 83
    const/4 v2, 0x3

    .line 84
    const-string v3, "Undo"

    .line 85
    .line 86
    const v4, 0x7f14050a

    .line 87
    .line 88
    .line 89
    invoke-direct/range {v0 .. v6}, Lhpf;-><init>(Ljava/lang/String;ILjava/lang/String;III)V

    .line 90
    .line 91
    .line 92
    sput-object v0, Lhpf;->d:Lhpf;

    .line 93
    .line 94
    const/4 v1, 0x3

    .line 95
    aput-object v0, v8, v1

    .line 96
    .line 97
    sput-object v8, Lhpf;->i:[Lhpf;

    .line 98
    .line 99
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;III)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lhpf;->e:Ljava/lang/String;

    .line 5
    .line 6
    iput p4, p0, Lhpf;->f:I

    .line 7
    .line 8
    iput p5, p0, Lhpf;->g:I

    .line 9
    .line 10
    iput p6, p0, Lhpf;->h:I

    .line 11
    .line 12
    return-void
.end method

.method public static values()[Lhpf;
    .locals 1

    .line 1
    sget-object v0, Lhpf;->i:[Lhpf;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lhpf;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lhpf;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;
    .locals 0

    .line 1
    iget p0, p0, Lhpf;->h:I

    .line 2
    .line 3
    invoke-virtual {p1, p0}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final b(Landroid/content/Context;)Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Lhpf;->f:I

    .line 2
    .line 3
    invoke-virtual {p1, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lhpf;->e:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method
