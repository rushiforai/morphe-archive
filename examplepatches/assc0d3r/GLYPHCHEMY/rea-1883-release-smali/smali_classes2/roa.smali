.class public final synthetic Lroa;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(ILandroid/content/Context;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Lroa;->a:I

    .line 5
    .line 6
    iput-object p2, p0, Lroa;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p3, p0, Lroa;->c:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lhtt;Landroid/support/v7/widget/RecyclerView;I)V
    .locals 0

    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lroa;->c:Ljava/lang/Object;

    iput-object p2, p0, Lroa;->b:Ljava/lang/Object;

    iput p3, p0, Lroa;->a:I

    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    iget-object v0, p0, Lroa;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Lhtt;

    .line 4
    .line 5
    iget-object v1, p0, Lroa;->b:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v1, Landroid/support/v7/widget/RecyclerView;

    .line 8
    .line 9
    iget p0, p0, Lroa;->a:I

    .line 10
    .line 11
    invoke-virtual {v0, v1, p0}, Lhtt;->E(Landroid/support/v7/widget/RecyclerView;I)V

    .line 12
    .line 13
    .line 14
    return-void
.end method
