.class public final Lvrr;
.super Lvtg;
.source "PG"


# direct methods
.method public constructor <init>(Labfv;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lvtg;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvrr;->a:Labfv;

    .line 5
    .line 6
    const/4 p1, 0x1

    .line 7
    iput p1, p0, Lvrr;->b:I

    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Integer;I)Lac;
    .locals 1

    .line 1
    iget-object p0, p0, Lvrr;->a:Labfv;

    .line 2
    .line 3
    new-instance v0, Lvrs;

    .line 4
    .line 5
    invoke-direct {v0}, Lvrs;-><init>()V

    .line 6
    .line 7
    .line 8
    invoke-static {p0, p1, p2}, Lvrs;->a(Labfv;Ljava/lang/Integer;I)Landroid/os/Bundle;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-virtual {v0, p0}, Lac;->ag(Landroid/os/Bundle;)V

    .line 13
    .line 14
    .line 15
    return-object v0
.end method
