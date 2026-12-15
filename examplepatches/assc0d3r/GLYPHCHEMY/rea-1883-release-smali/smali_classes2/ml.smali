.class public final synthetic Lml;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcdf;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lml;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lml;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public synthetic constructor <init>(Lmr;I)V
    .locals 0

    .line 9
    iput p2, p0, Lml;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lml;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final du(Lcdh;Lcda;)V
    .locals 1

    .line 1
    iget p1, p0, Lml;->$cid:I

    .line 2
    .line 3
    if-eqz p1, :cond_2

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p1, v0, :cond_1

    .line 7
    .line 8
    const/4 v0, 0x2

    .line 9
    if-eq p1, v0, :cond_0

    .line 10
    .line 11
    sget-object p1, Lcda;->ON_START:Lcda;

    .line 12
    .line 13
    if-ne p2, p1, :cond_3

    .line 14
    .line 15
    iget-object p0, p0, Lml;->a:Ljava/lang/Object;

    .line 16
    .line 17
    invoke-interface {p0}, Lckr;->R()Lckq;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    const-class p1, Lcdt;

    .line 22
    .line 23
    invoke-virtual {p0, p1}, Lckq;->c(Ljava/lang/Class;)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    iget-object p0, p0, Lml;->a:Ljava/lang/Object;

    .line 28
    .line 29
    invoke-virtual {p2}, Lcda;->a()Lcdb;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    check-cast p0, Ladjd;

    .line 34
    .line 35
    invoke-virtual {p0, p1}, Ladjd;->e(Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_1
    sget-object p1, Lcda;->ON_STOP:Lcda;

    .line 40
    .line 41
    if-ne p2, p1, :cond_3

    .line 42
    .line 43
    iget-object p0, p0, Lml;->a:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast p0, Lac;

    .line 46
    .line 47
    iget-object p0, p0, Lac;->R:Landroid/view/View;

    .line 48
    .line 49
    if-eqz p0, :cond_3

    .line 50
    .line 51
    invoke-virtual {p0}, Landroid/view/View;->cancelPendingInputEvents()V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_2
    sget-object p1, Lcda;->ON_STOP:Lcda;

    .line 56
    .line 57
    if-ne p2, p1, :cond_3

    .line 58
    .line 59
    iget-object p0, p0, Lml;->a:Ljava/lang/Object;

    .line 60
    .line 61
    check-cast p0, Lmr;

    .line 62
    .line 63
    invoke-virtual {p0}, Lmr;->getWindow()Landroid/view/Window;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    if-eqz p0, :cond_3

    .line 68
    .line 69
    invoke-virtual {p0}, Landroid/view/Window;->peekDecorView()Landroid/view/View;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    if-eqz p0, :cond_3

    .line 74
    .line 75
    invoke-virtual {p0}, Landroid/view/View;->cancelPendingInputEvents()V

    .line 76
    .line 77
    .line 78
    :cond_3
    :goto_0
    return-void
.end method
