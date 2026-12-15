.class public final Lehr;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lehq;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lehl;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lehr;->a:Lehq;

    .line 7
    .line 8
    return-void
.end method

.method public static a(ILehn;)Lbmv;
    .locals 2

    .line 1
    new-instance v0, Lbmx;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lbmx;-><init>(I)V

    .line 4
    .line 5
    .line 6
    sget-object p0, Lehr;->a:Lehq;

    .line 7
    .line 8
    new-instance v1, Leho;

    .line 9
    .line 10
    invoke-direct {v1, v0, p1, p0}, Leho;-><init>(Lbmv;Lehn;Lehq;)V

    .line 11
    .line 12
    .line 13
    return-object v1
.end method
