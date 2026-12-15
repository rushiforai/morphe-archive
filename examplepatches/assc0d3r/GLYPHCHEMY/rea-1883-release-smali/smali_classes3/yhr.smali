.class public final Lyhr;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lykz;

.field public static final b:Lykz;

.field public static final c:Lydg;

.field public static final d:Lykb;

.field public static final e:Lykf;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lyee;

    .line 2
    .line 3
    const/16 v1, 0x13

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lyee;-><init>(I)V

    .line 6
    .line 7
    .line 8
    new-instance v1, Lykz;

    .line 9
    .line 10
    const-class v2, Lyhx;

    .line 11
    .line 12
    const-class v3, Lydd;

    .line 13
    .line 14
    invoke-direct {v1, v2, v3, v0}, Lykz;-><init>(Ljava/lang/Class;Ljava/lang/Class;Lyky;)V

    .line 15
    .line 16
    .line 17
    sput-object v1, Lyhr;->a:Lykz;

    .line 18
    .line 19
    new-instance v0, Lyee;

    .line 20
    .line 21
    const/16 v1, 0x14

    .line 22
    .line 23
    invoke-direct {v0, v1}, Lyee;-><init>(I)V

    .line 24
    .line 25
    .line 26
    new-instance v1, Lykz;

    .line 27
    .line 28
    const-class v2, Lyhy;

    .line 29
    .line 30
    const-class v4, Lyde;

    .line 31
    .line 32
    invoke-direct {v1, v2, v4, v0}, Lykz;-><init>(Ljava/lang/Class;Ljava/lang/Class;Lyky;)V

    .line 33
    .line 34
    .line 35
    sput-object v1, Lyhr;->b:Lykz;

    .line 36
    .line 37
    sget-object v0, Lyns;->a:Lyns;

    .line 38
    .line 39
    const-class v0, Lyns;

    .line 40
    .line 41
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 42
    .line 43
    .line 44
    new-instance v0, Lykf;

    .line 45
    .line 46
    const-string v1, "type.googleapis.com/google.crypto.tink.EciesAeadHkdfPrivateKey"

    .line 47
    .line 48
    invoke-direct {v0, v1, v3}, Lykf;-><init>(Ljava/lang/String;Ljava/lang/Class;)V

    .line 49
    .line 50
    .line 51
    sput-object v0, Lyhr;->e:Lykf;

    .line 52
    .line 53
    sget-object v0, Lynt;->a:Lynt;

    .line 54
    .line 55
    const-class v0, Lynt;

    .line 56
    .line 57
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 58
    .line 59
    .line 60
    new-instance v0, Lykg;

    .line 61
    .line 62
    const-string v1, "type.googleapis.com/google.crypto.tink.EciesAeadHkdfPublicKey"

    .line 63
    .line 64
    const/4 v2, 0x5

    .line 65
    invoke-direct {v0, v1, v4, v2}, Lykg;-><init>(Ljava/lang/String;Ljava/lang/Class;I)V

    .line 66
    .line 67
    .line 68
    sput-object v0, Lyhr;->c:Lydg;

    .line 69
    .line 70
    new-instance v0, Lyed;

    .line 71
    .line 72
    const/16 v1, 0x11

    .line 73
    .line 74
    invoke-direct {v0, v1}, Lyed;-><init>(I)V

    .line 75
    .line 76
    .line 77
    sput-object v0, Lyhr;->d:Lykb;

    .line 78
    .line 79
    return-void
.end method
