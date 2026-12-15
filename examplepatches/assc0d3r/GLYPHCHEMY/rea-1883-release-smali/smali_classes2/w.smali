.class final Lw;
.super Lab;
.source "PG"


# instance fields
.field final synthetic a:Lac;


# direct methods
.method public constructor <init>(Lac;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lw;->a:Lac;

    .line 2
    .line 3
    invoke-direct {p0}, Lab;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    iget-object p0, p0, Lw;->a:Lac;

    .line 2
    .line 3
    iget-object v0, p0, Lac;->D:Lak;

    .line 4
    .line 5
    iget-object v0, v0, Lak;->c:Landroid/content/Context;

    .line 6
    .line 7
    iget-object p0, p0, Lac;->af:Lliv;

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Lliv;->g(Landroid/content/Context;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method
