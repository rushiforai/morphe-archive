.class public final Lyfg;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lykz;

.field public static final b:Lykb;

.field public static final c:Lydg;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lyee;

    .line 2
    .line 3
    const/16 v1, 0xc

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lyee;-><init>(I)V

    .line 6
    .line 7
    .line 8
    new-instance v1, Lykz;

    .line 9
    .line 10
    const-class v2, Lyff;

    .line 11
    .line 12
    const-class v3, Lycz;

    .line 13
    .line 14
    invoke-direct {v1, v2, v3, v0}, Lykz;-><init>(Ljava/lang/Class;Ljava/lang/Class;Lyky;)V

    .line 15
    .line 16
    .line 17
    sput-object v1, Lyfg;->a:Lykz;

    .line 18
    .line 19
    new-instance v0, Lyed;

    .line 20
    .line 21
    const/16 v1, 0xb

    .line 22
    .line 23
    invoke-direct {v0, v1}, Lyed;-><init>(I)V

    .line 24
    .line 25
    .line 26
    sput-object v0, Lyfg;->b:Lykb;

    .line 27
    .line 28
    sget-object v0, Lynm;->a:Lynm;

    .line 29
    .line 30
    const-class v0, Lynm;

    .line 31
    .line 32
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 33
    .line 34
    .line 35
    new-instance v0, Lykg;

    .line 36
    .line 37
    const-string v1, "type.googleapis.com/google.crypto.tink.ChaCha20Poly1305Key"

    .line 38
    .line 39
    const/4 v2, 0x3

    .line 40
    invoke-direct {v0, v1, v3, v2}, Lykg;-><init>(Ljava/lang/String;Ljava/lang/Class;I)V

    .line 41
    .line 42
    .line 43
    sput-object v0, Lyfg;->c:Lydg;

    .line 44
    .line 45
    return-void
.end method
