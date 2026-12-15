.class final Lqol;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labzc;


# static fields
.field public static final a:Labyy;


# instance fields
.field private final b:Lqok;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lqoe;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Labyy;

    .line 7
    .line 8
    const-string v2, ""

    .line 9
    .line 10
    invoke-direct {v1, v2, v0}, Labyy;-><init>(Ljava/lang/String;Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    sput-object v1, Lqol;->a:Labyy;

    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lqok;

    .line 5
    .line 6
    invoke-direct {v0}, Lqok;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lqol;->b:Lqok;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Lacce;Labyz;Labza;)Lzwz;
    .locals 3

    .line 1
    new-instance v0, Lqoi;

    .line 2
    .line 3
    iget-object p0, p0, Lqol;->b:Lqok;

    .line 4
    .line 5
    invoke-virtual {p2, p0}, Labyz;->h(Lzwz;)Labyz;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p2, Lqol;->a:Labyy;

    .line 10
    .line 11
    new-instance v1, Lqog;

    .line 12
    .line 13
    invoke-virtual {p3}, Labza;->a()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    iget-object v2, p1, Lacce;->b:Ljava/lang/String;

    .line 17
    .line 18
    invoke-direct {v1, v2}, Lqog;-><init>(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p0, p2, v1}, Labyz;->e(Labyy;Ljava/lang/Object;)Labyz;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-direct {v0, p1, p0, p3}, Lqoi;-><init>(Lacce;Labyz;Labza;)V

    .line 26
    .line 27
    .line 28
    return-object v0
.end method
