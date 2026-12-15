.class public final Ldse;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic a:[Laczx;


# instance fields
.field public final b:Landroid/service/personalcontext/insight/BundleInsight$Builder;

.field public final c:Ldis;

.field public final d:Ldis;

.field public final e:Ldir;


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
    const-class v4, Ldse;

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
    const-string v2, "insightTypeName"

    .line 21
    .line 22
    const-string v3, "getInsightTypeName()Ljava/lang/String;"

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
    sput-object v0, Ldse;->a:[Laczx;

    .line 31
    .line 32
    return-void
.end method

.method public constructor <init>(Landroid/service/personalcontext/insight/BundleInsight$Builder;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ldse;->b:Landroid/service/personalcontext/insight/BundleInsight$Builder;

    .line 5
    .line 6
    new-instance p1, Ldir;

    .line 7
    .line 8
    new-instance v0, Ldmu;

    .line 9
    .line 10
    const/16 v1, 0x13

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
    iput-object p1, p0, Ldse;->e:Ldir;

    .line 19
    .line 20
    new-instance p1, Ldis;

    .line 21
    .line 22
    new-instance v0, Ldmu;

    .line 23
    .line 24
    const/16 v1, 0x14

    .line 25
    .line 26
    invoke-direct {v0, p0, v1}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 27
    .line 28
    .line 29
    invoke-direct {p1, v0}, Ldis;-><init>(Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    iput-object p1, p0, Ldse;->c:Ldis;

    .line 33
    .line 34
    new-instance p1, Ldis;

    .line 35
    .line 36
    new-instance v0, Lewh;

    .line 37
    .line 38
    const/4 v1, 0x1

    .line 39
    invoke-direct {v0, p0, v1}, Lewh;-><init>(Ljava/lang/Object;I)V

    .line 40
    .line 41
    .line 42
    invoke-direct {p1, v0}, Ldis;-><init>(Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    iput-object p1, p0, Ldse;->d:Ldis;

    .line 46
    .line 47
    return-void
.end method
