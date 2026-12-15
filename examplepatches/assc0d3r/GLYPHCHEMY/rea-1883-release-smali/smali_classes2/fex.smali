.class final Lfex;
.super Ltsg;
.source "PG"


# instance fields
.field final synthetic a:Lffh;


# direct methods
.method public constructor <init>(Lffh;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfex;->a:Lffh;

    .line 5
    .line 6
    invoke-direct {p0}, Ltsg;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method protected final a(Ltsh;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lfex;->a:Lffh;

    .line 2
    .line 3
    iget-object p0, p0, Lffh;->b:Landroid/view/View;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-static {}, Ltsh;->a()I

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-virtual {p0, v0, v0, v0, p1}, Landroid/view/View;->setPadding(IIII)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method
