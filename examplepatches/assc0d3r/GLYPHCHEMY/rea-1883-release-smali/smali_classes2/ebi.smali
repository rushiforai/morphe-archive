.class public final Lebi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Leax;


# static fields
.field public static final a:Lebi;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lebi;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    invoke-direct {v0, v1, v2}, Lebi;-><init>(I[B)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lebi;->a:Lebi;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lebi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public constructor <init>(I[B)V
    .locals 0
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 7
    iput p1, p0, Lebi;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final b(Lebb;)Leaw;
    .locals 4

    .line 1
    iget p0, p0, Lebi;->$cid:I

    .line 2
    .line 3
    const-class v0, Ljava/io/InputStream;

    .line 4
    .line 5
    if-eqz p0, :cond_5

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    if-eq p0, v1, :cond_4

    .line 9
    .line 10
    const/4 v1, 0x2

    .line 11
    if-eq p0, v1, :cond_3

    .line 12
    .line 13
    const-class v2, Ljava/nio/ByteBuffer;

    .line 14
    .line 15
    const/4 v3, 0x3

    .line 16
    if-eq p0, v3, :cond_2

    .line 17
    .line 18
    const/4 v1, 0x4

    .line 19
    if-eq p0, v1, :cond_1

    .line 20
    .line 21
    const/4 v0, 0x5

    .line 22
    if-eq p0, v0, :cond_0

    .line 23
    .line 24
    const-class p0, Lean;

    .line 25
    .line 26
    new-instance v0, Lebj;

    .line 27
    .line 28
    invoke-virtual {p1, p0, v2}, Lebb;->a(Ljava/lang/Class;Ljava/lang/Class;)Leaw;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    invoke-direct {v0, p0}, Lebj;-><init>(Leaw;)V

    .line 33
    .line 34
    .line 35
    goto :goto_1

    .line 36
    :cond_0
    new-instance v0, Leam;

    .line 37
    .line 38
    const-class p0, Landroid/net/Uri;

    .line 39
    .line 40
    invoke-virtual {p1, p0, v2}, Lebb;->a(Ljava/lang/Class;Ljava/lang/Class;)Leaw;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    invoke-direct {v0, p0, v3}, Leam;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    goto :goto_1

    .line 48
    :cond_1
    new-instance p0, Lowp;

    .line 49
    .line 50
    new-instance p1, Lovl;

    .line 51
    .line 52
    invoke-direct {p1, v3}, Lovl;-><init>(I)V

    .line 53
    .line 54
    .line 55
    invoke-direct {p0, v0, p1}, Lowp;-><init>(Ljava/lang/Class;Ljava/util/function/Function;)V

    .line 56
    .line 57
    .line 58
    move-object v0, p0

    .line 59
    goto :goto_1

    .line 60
    :cond_2
    new-instance v0, Lowp;

    .line 61
    .line 62
    new-instance p0, Lovl;

    .line 63
    .line 64
    invoke-direct {p0, v1}, Lovl;-><init>(I)V

    .line 65
    .line 66
    .line 67
    invoke-direct {v0, v2, p0}, Lowp;-><init>(Ljava/lang/Class;Ljava/util/function/Function;)V

    .line 68
    .line 69
    .line 70
    goto :goto_1

    .line 71
    :cond_3
    const-class p0, Lean;

    .line 72
    .line 73
    new-instance v1, Leam;

    .line 74
    .line 75
    invoke-virtual {p1, p0, v0}, Lebb;->a(Ljava/lang/Class;Ljava/lang/Class;)Leaw;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    const/4 p1, 0x6

    .line 80
    invoke-direct {v1, p0, p1}, Leam;-><init>(Ljava/lang/Object;I)V

    .line 81
    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_4
    sget-object v0, Leba;->a:Leba;

    .line 85
    .line 86
    goto :goto_1

    .line 87
    :cond_5
    const-class p0, Lean;

    .line 88
    .line 89
    new-instance v1, Lebj;

    .line 90
    .line 91
    invoke-virtual {p1, p0, v0}, Lebb;->a(Ljava/lang/Class;Ljava/lang/Class;)Leaw;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    invoke-direct {v1, p0}, Lebj;-><init>(Leaw;)V

    .line 96
    .line 97
    .line 98
    :goto_0
    move-object v0, v1

    .line 99
    :goto_1
    return-object v0
.end method

.method public final c()V
    .locals 0

    .line 1
    return-void
.end method
