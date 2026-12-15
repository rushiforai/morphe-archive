.class final Ldl;
.super Lbpg;
.source "PG"


# instance fields
.field final synthetic a:Ldn;


# direct methods
.method public constructor <init>(Ldn;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ldl;->a:Ldn;

    .line 2
    .line 3
    invoke-direct {p0}, Lbpg;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    iget-object p0, p0, Ldl;->a:Ldn;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    iput-object v0, p0, Ldn;->l:Lep;

    .line 5
    .line 6
    iget-object p0, p0, Ldn;->c:Landroid/support/v7/widget/ActionBarContainer;

    .line 7
    .line 8
    invoke-virtual {p0}, Landroid/support/v7/widget/ActionBarContainer;->requestLayout()V

    .line 9
    .line 10
    .line 11
    return-void
.end method
