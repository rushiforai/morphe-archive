.class public final synthetic Lmtb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmtj;


# instance fields
.field public final synthetic a:Lmtg;


# direct methods
.method public synthetic constructor <init>(Lmtg;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmtb;->a:Lmtg;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Z)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lmtb;->a:Lmtg;

    .line 4
    .line 5
    invoke-virtual {p0}, Lmtg;->x()Z

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Lmtg;->w()V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lmtg;->k:Lmtj;

    .line 15
    .line 16
    if-eqz p0, :cond_0

    .line 17
    .line 18
    const/4 p1, 0x1

    .line 19
    invoke-interface {p0, p1}, Lmtj;->a(Z)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method
