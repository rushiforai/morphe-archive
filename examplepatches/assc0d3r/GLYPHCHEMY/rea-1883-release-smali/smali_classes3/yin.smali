.class public final Lyin;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lylc;


# static fields
.field public static final a:Lyin;

.field public static final b:Lykz;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lyin;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lyin;->a:Lyin;

    .line 7
    .line 8
    new-instance v0, Lyij;

    .line 9
    .line 10
    const/4 v1, 0x6

    .line 11
    invoke-direct {v0, v1}, Lyij;-><init>(I)V

    .line 12
    .line 13
    .line 14
    new-instance v1, Lykz;

    .line 15
    .line 16
    const-class v2, Lyki;

    .line 17
    .line 18
    const-class v3, Lydd;

    .line 19
    .line 20
    invoke-direct {v1, v2, v3, v0}, Lykz;-><init>(Ljava/lang/Class;Ljava/lang/Class;Lyky;)V

    .line 21
    .line 22
    .line 23
    sput-object v1, Lyin;->b:Lykz;

    .line 24
    .line 25
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Class;
    .locals 0

    .line 1
    const-class p0, Lydd;

    .line 2
    .line 3
    return-object p0
.end method
