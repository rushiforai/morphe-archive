.class public final synthetic Lmsz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmtj;


# instance fields
.field public final synthetic a:Lmtg;

.field public final synthetic b:Landroid/view/View;

.field public final synthetic c:Lmtg;


# direct methods
.method public synthetic constructor <init>(Lmtg;Landroid/view/View;Lmtg;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmsz;->a:Lmtg;

    .line 5
    .line 6
    iput-object p2, p0, Lmsz;->b:Landroid/view/View;

    .line 7
    .line 8
    iput-object p3, p0, Lmsz;->c:Lmtg;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Z)V
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    iget-object p1, p0, Lmsz;->b:Landroid/view/View;

    .line 4
    .line 5
    iget-object v0, p0, Lmsz;->a:Lmtg;

    .line 6
    .line 7
    iget-object v1, v0, Lmtg;->h:Landroid/view/View;

    .line 8
    .line 9
    if-ne v1, p1, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lmsz;->c:Lmtg;

    .line 12
    .line 13
    iget-object v1, v0, Lmtg;->p:Lmtg;

    .line 14
    .line 15
    if-ne v1, p0, :cond_0

    .line 16
    .line 17
    invoke-virtual {p1}, Landroid/view/View;->getId()I

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    invoke-virtual {v0}, Lmtg;->e()V

    .line 22
    .line 23
    .line 24
    invoke-virtual {v0, p0}, Lmtg;->m(I)V

    .line 25
    .line 26
    .line 27
    :cond_0
    return-void
.end method
