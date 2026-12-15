.class public final Lmet;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lrig;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field private static final b:Lktq;

.field private static final c:Lktq;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lktq;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lmet;->c:Lktq;

    .line 7
    .line 8
    new-instance v1, Lmes;

    .line 9
    .line 10
    invoke-direct {v1}, Lmes;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v1, Lmet;->b:Lktq;

    .line 14
    .line 15
    new-instance v2, Lrig;

    .line 16
    .line 17
    const-string v3, "Phenotype.API"

    .line 18
    .line 19
    invoke-direct {v2, v3, v1, v0}, Lrig;-><init>(Ljava/lang/String;Lktq;Lktq;)V

    .line 20
    .line 21
    .line 22
    sput-object v2, Lmet;->a:Lrig;

    .line 23
    .line 24
    return-void
.end method
