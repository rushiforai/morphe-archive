.class public final Lymi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lylc;


# static fields
.field public static final a:Lymi;

.field public static final b:Lykz;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lymi;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lymi;->a:Lymi;

    .line 7
    .line 8
    new-instance v0, Lyij;

    .line 9
    .line 10
    const/16 v1, 0xe

    .line 11
    .line 12
    invoke-direct {v0, v1}, Lyij;-><init>(I)V

    .line 13
    .line 14
    .line 15
    new-instance v1, Lykz;

    .line 16
    .line 17
    const-class v2, Lyki;

    .line 18
    .line 19
    const-class v3, Lydr;

    .line 20
    .line 21
    invoke-direct {v1, v2, v3, v0}, Lykz;-><init>(Ljava/lang/Class;Ljava/lang/Class;Lyky;)V

    .line 22
    .line 23
    .line 24
    sput-object v1, Lymi;->b:Lykz;

    .line 25
    .line 26
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Class;
    .locals 0

    .line 1
    const-class p0, Lydr;

    .line 2
    .line 3
    return-object p0
.end method
