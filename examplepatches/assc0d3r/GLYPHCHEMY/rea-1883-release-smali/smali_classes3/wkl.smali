.class public final Lwkl;
.super Lwkj;
.source "PG"


# static fields
.field public static final d:Lbax;


# instance fields
.field public final e:Lwjn;

.field public final f:Ljava/util/Map;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Lbay;->a:Lbax;

    .line 2
    .line 3
    sput-object v0, Lwkl;->d:Lbax;

    .line 4
    .line 5
    return-void
.end method

.method public constructor <init>(Lwjn;Lbax;)V
    .locals 6

    .line 1
    const-string v0, "defaultEasing"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-wide/16 v1, 0x0

    .line 7
    .line 8
    const-wide/16 v3, 0x0

    .line 9
    .line 10
    move-object v0, p0

    .line 11
    move-object v5, p2

    .line 12
    invoke-direct/range {v0 .. v5}, Lwkj;-><init>(JJLbax;)V

    .line 13
    .line 14
    .line 15
    iput-object p1, v0, Lwkl;->e:Lwjn;

    .line 16
    .line 17
    new-instance p0, Ljava/util/LinkedHashMap;

    .line 18
    .line 19
    invoke-direct {p0}, Ljava/util/LinkedHashMap;-><init>()V

    .line 20
    .line 21
    .line 22
    iput-object p0, v0, Lwkl;->f:Ljava/util/Map;

    .line 23
    .line 24
    return-void
.end method
