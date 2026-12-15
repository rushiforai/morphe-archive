.class public final synthetic Ljti;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgpm;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Ljti;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljti;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ljti;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(I)V
    .locals 3

    .line 1
    iget v0, p0, Ljti;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Ljti;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;

    .line 8
    .line 9
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->d:Lgpk;

    .line 10
    .line 11
    sget-object v2, Lgpk;->b:Lgpk;

    .line 12
    .line 13
    if-ne v1, v2, :cond_0

    .line 14
    .line 15
    const/4 v1, 0x1

    .line 16
    if-ne p1, v1, :cond_0

    .line 17
    .line 18
    sget-object p0, Lgpk;->a:Lgpk;

    .line 19
    .line 20
    invoke-virtual {v0, p0, v1}, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->h(Lgpk;Z)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    iget-object p0, p0, Ljti;->b:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast p0, Lgpn;

    .line 27
    .line 28
    iget-object p0, p0, Lgpn;->b:Lgpm;

    .line 29
    .line 30
    invoke-interface {p0, p1}, Lgpm;->a(I)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_1
    iget-object v0, p0, Ljti;->b:Ljava/lang/Object;

    .line 35
    .line 36
    iget-object p0, p0, Ljti;->a:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast p0, Ljto;

    .line 39
    .line 40
    invoke-virtual {p0, p1, v0}, Ljto;->o(ILjava/lang/Runnable;)V

    .line 41
    .line 42
    .line 43
    :goto_0
    return-void
.end method
