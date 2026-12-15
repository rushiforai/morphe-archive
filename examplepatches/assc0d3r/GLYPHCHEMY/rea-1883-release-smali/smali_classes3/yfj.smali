.class public final Lyfj;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lykz;

.field public static final b:Lydg;

.field public static final c:Lykb;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lyee;

    .line 2
    .line 3
    const/16 v1, 0xd

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lyee;-><init>(I)V

    .line 6
    .line 7
    .line 8
    new-instance v1, Lykz;

    .line 9
    .line 10
    const-class v2, Lyfm;

    .line 11
    .line 12
    const-class v3, Lycz;

    .line 13
    .line 14
    invoke-direct {v1, v2, v3, v0}, Lykz;-><init>(Ljava/lang/Class;Ljava/lang/Class;Lyky;)V

    .line 15
    .line 16
    .line 17
    sput-object v1, Lyfj;->a:Lykz;

    .line 18
    .line 19
    sget-object v0, Lyoo;->a:Lyoo;

    .line 20
    .line 21
    const-class v0, Lyoo;

    .line 22
    .line 23
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 24
    .line 25
    .line 26
    new-instance v0, Lykg;

    .line 27
    .line 28
    const-string v1, "type.googleapis.com/google.crypto.tink.KmsAeadKey"

    .line 29
    .line 30
    const/4 v2, 0x6

    .line 31
    invoke-direct {v0, v1, v3, v2}, Lykg;-><init>(Ljava/lang/String;Ljava/lang/Class;I)V

    .line 32
    .line 33
    .line 34
    sput-object v0, Lyfj;->b:Lydg;

    .line 35
    .line 36
    new-instance v0, Lyed;

    .line 37
    .line 38
    const/16 v1, 0xc

    .line 39
    .line 40
    invoke-direct {v0, v1}, Lyed;-><init>(I)V

    .line 41
    .line 42
    .line 43
    sput-object v0, Lyfj;->c:Lykb;

    .line 44
    .line 45
    return-void
.end method
