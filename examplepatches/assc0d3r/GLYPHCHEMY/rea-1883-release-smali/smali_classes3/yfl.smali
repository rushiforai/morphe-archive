.class public final Lyfl;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lydg;

.field public static final b:Lykb;

.field public static final c:Lykz;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    sget-object v0, Lyoq;->a:Lyoq;

    .line 2
    .line 3
    const-class v0, Lyoq;

    .line 4
    .line 5
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 6
    .line 7
    .line 8
    new-instance v0, Lykg;

    .line 9
    .line 10
    const-class v1, Lycz;

    .line 11
    .line 12
    const/4 v2, 0x3

    .line 13
    const-string v3, "type.googleapis.com/google.crypto.tink.KmsEnvelopeAeadKey"

    .line 14
    .line 15
    invoke-direct {v0, v3, v1, v2}, Lykg;-><init>(Ljava/lang/String;Ljava/lang/Class;I)V

    .line 16
    .line 17
    .line 18
    sput-object v0, Lyfl;->a:Lydg;

    .line 19
    .line 20
    new-instance v0, Lyed;

    .line 21
    .line 22
    const/16 v2, 0xd

    .line 23
    .line 24
    invoke-direct {v0, v2}, Lyed;-><init>(I)V

    .line 25
    .line 26
    .line 27
    sput-object v0, Lyfl;->b:Lykb;

    .line 28
    .line 29
    new-instance v0, Lyee;

    .line 30
    .line 31
    const/16 v2, 0xe

    .line 32
    .line 33
    invoke-direct {v0, v2}, Lyee;-><init>(I)V

    .line 34
    .line 35
    .line 36
    new-instance v2, Lykz;

    .line 37
    .line 38
    const-class v3, Lyfq;

    .line 39
    .line 40
    invoke-direct {v2, v3, v1, v0}, Lykz;-><init>(Ljava/lang/Class;Ljava/lang/Class;Lyky;)V

    .line 41
    .line 42
    .line 43
    sput-object v2, Lyfl;->c:Lykz;

    .line 44
    .line 45
    return-void
.end method
