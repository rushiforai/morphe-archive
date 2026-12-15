.class public final synthetic Ladeo;
.super Lacys;
.source "PG"


# static fields
.field public static final a:Ladeo;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Ladeo;

    .line 2
    .line 3
    invoke-direct {v0}, Ladeo;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ladeo;->a:Ladeo;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>()V
    .locals 3

    .line 1
    const-class v0, Ladds;

    .line 2
    .line 3
    const-string v1, "parent"

    .line 4
    .line 5
    const-string v2, "getParent()Lkotlinx/coroutines/Job;"

    .line 6
    .line 7
    invoke-direct {p0, v0, v1, v2}, Lacys;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final f(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladds;

    .line 2
    .line 3
    invoke-interface {p1}, Ladds;->s()Ladds;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
