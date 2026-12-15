.class final Lqok;
.super Lzwz;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0}, Lzwz;-><init>([B)V

    .line 3
    .line 4
    .line 5
    return-void
.end method


# virtual methods
.method public final c(Labze;)Labzf;
    .locals 1

    .line 1
    new-instance p0, Lqoj;

    .line 2
    .line 3
    iget-object p1, p1, Labze;->a:Labyz;

    .line 4
    .line 5
    sget-object v0, Lqol;->a:Labyy;

    .line 6
    .line 7
    invoke-virtual {p1, v0}, Labyz;->f(Labyy;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    check-cast p1, Lqof;

    .line 12
    .line 13
    invoke-direct {p0, p1}, Lqoj;-><init>(Lqof;)V

    .line 14
    .line 15
    .line 16
    return-object p0
.end method
