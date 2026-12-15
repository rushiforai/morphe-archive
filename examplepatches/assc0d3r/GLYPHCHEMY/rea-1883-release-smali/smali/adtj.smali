.class public final Ladtj;
.super Ladtl;
.source "PG"


# static fields
.field public static final a:Ladtj;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Ladtj;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ladtj;->a:Ladtj;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Laczr;Ljava/lang/Object;)Ladtl;
    .locals 1

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    new-instance v0, Ladtk;

    .line 4
    .line 5
    invoke-direct {v0, p1, p2, p0}, Ladtk;-><init>(Laczr;Ljava/lang/Object;Ladtl;)V

    .line 6
    .line 7
    .line 8
    move-object p0, v0

    .line 9
    :cond_0
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "{}"

    .line 2
    .line 3
    return-object p0
.end method
