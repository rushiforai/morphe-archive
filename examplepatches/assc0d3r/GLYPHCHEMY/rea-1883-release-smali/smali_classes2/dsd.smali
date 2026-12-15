.class public final Ldsd;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic a:[Laczx;


# instance fields
.field public final b:Landroid/service/personalcontext/hint/BundleHint$Builder;

.field public final c:Ldir;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const/4 v0, 0x2

    .line 2
    new-array v0, v0, [Laczx;

    .line 3
    .line 4
    new-instance v1, Lacyp;

    .line 5
    .line 6
    const-string v2, "dataBundle"

    .line 7
    .line 8
    const-string v3, "getDataBundle()Landroid/os/Bundle;"

    .line 9
    .line 10
    const-class v4, Ldsd;

    .line 11
    .line 12
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    const/4 v2, 0x0

    .line 16
    aput-object v1, v0, v2

    .line 17
    .line 18
    new-instance v1, Lacyp;

    .line 19
    .line 20
    const-string v2, "hintTypeName"

    .line 21
    .line 22
    const-string v3, "getHintTypeName()Ljava/lang/String;"

    .line 23
    .line 24
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    const/4 v2, 0x1

    .line 28
    aput-object v1, v0, v2

    .line 29
    .line 30
    sput-object v0, Ldsd;->a:[Laczx;

    .line 31
    .line 32
    return-void
.end method

.method public constructor <init>(Landroid/service/personalcontext/hint/BundleHint$Builder;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ldsd;->b:Landroid/service/personalcontext/hint/BundleHint$Builder;

    .line 5
    .line 6
    new-instance p1, Ldir;

    .line 7
    .line 8
    new-instance v0, Ldmu;

    .line 9
    .line 10
    const/16 v1, 0x12

    .line 11
    .line 12
    invoke-direct {v0, p0, v1}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    invoke-direct {p1, v0}, Ldir;-><init>(Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    iput-object p1, p0, Ldsd;->c:Ldir;

    .line 19
    .line 20
    return-void
.end method
