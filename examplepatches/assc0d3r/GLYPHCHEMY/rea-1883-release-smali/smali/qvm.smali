.class public final synthetic Lqvm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lomf;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lqvm;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lqvm;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lqvm;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final flagUpdated(Lomh;)V
    .locals 0

    .line 1
    iget p1, p0, Lqvm;->$cid:I

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    iget-object p1, p0, Lqvm;->b:Ljava/lang/Object;

    .line 6
    .line 7
    iget-object p0, p0, Lqvm;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast p0, Lqbu;

    .line 10
    .line 11
    check-cast p1, Lqbs;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lqbu;->e(Lqbs;)V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    iget-object p1, p0, Lqvm;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p1, Lqvn;

    .line 20
    .line 21
    iget-object p1, p1, Lqvn;->b:Lwsj;

    .line 22
    .line 23
    iget-object p0, p0, Lqvm;->b:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p0, Landroid/content/Context;

    .line 26
    .line 27
    invoke-static {p0, p1}, Lqvn;->a(Landroid/content/Context;Lwsj;)V

    .line 28
    .line 29
    .line 30
    :goto_0
    return-void
.end method
