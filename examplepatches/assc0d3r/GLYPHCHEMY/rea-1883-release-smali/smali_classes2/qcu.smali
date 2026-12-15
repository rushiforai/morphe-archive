.class public final synthetic Lqcu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/app/MemoryBudgetManager$OnOverBudgetListener;


# instance fields
.field public final synthetic a:Lacxs;


# direct methods
.method public synthetic constructor <init>(Lacxs;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqcu;->a:Lacxs;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final onOverBudget(J)V
    .locals 0

    .line 1
    iget-object p0, p0, Lqcu;->a:Lacxs;

    .line 2
    .line 3
    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    return-void
.end method
