.class public final Lons;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final b:Lkwf;


# instance fields
.field public final a:Laawz;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lkwf;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lons;->b:Lkwf;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Laawz;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lons;->a:Laawz;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic a()Lonr;
    .locals 1

    .line 1
    iget-object p0, p0, Lons;->a:Laawz;

    .line 2
    .line 3
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const-string v0, "build(...)"

    .line 8
    .line 9
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    check-cast p0, Lonr;

    .line 13
    .line 14
    return-object p0
.end method

.method public final b(D)V
    .locals 1

    .line 1
    iget-object p0, p0, Lons;->a:Laawz;

    .line 2
    .line 3
    invoke-virtual {p0}, Laawz;->O()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 7
    .line 8
    check-cast p0, Lonr;

    .line 9
    .line 10
    sget-object v0, Lonr;->a:Lonr;

    .line 11
    .line 12
    const/4 v0, 0x3

    .line 13
    iput v0, p0, Lonr;->b:I

    .line 14
    .line 15
    invoke-static {p1, p2}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    iput-object p1, p0, Lonr;->c:Ljava/lang/Object;

    .line 20
    .line 21
    return-void
.end method

.method public final c(J)V
    .locals 1

    .line 1
    iget-object p0, p0, Lons;->a:Laawz;

    .line 2
    .line 3
    invoke-virtual {p0}, Laawz;->O()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 7
    .line 8
    check-cast p0, Lonr;

    .line 9
    .line 10
    sget-object v0, Lonr;->a:Lonr;

    .line 11
    .line 12
    const/4 v0, 0x2

    .line 13
    iput v0, p0, Lonr;->b:I

    .line 14
    .line 15
    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    iput-object p1, p0, Lonr;->c:Ljava/lang/Object;

    .line 20
    .line 21
    return-void
.end method
