.class public final synthetic Ljma;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgxh;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljma;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljma;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lgxe;)V
    .locals 2

    .line 1
    iget v0, p0, Ljma;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_3

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_2

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_1

    .line 13
    .line 14
    iget-object p0, p0, Ljma;->a:Ljava/lang/Object;

    .line 15
    .line 16
    const/4 v1, 0x4

    .line 17
    if-eq v0, v1, :cond_0

    .line 18
    .line 19
    sget-object p1, Lnev;->b:Lnev;

    .line 20
    .line 21
    check-cast p0, Ljuf;

    .line 22
    .line 23
    invoke-virtual {p0, p1}, Ljuf;->o(Lnev;)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    sget-object v0, Lnev;->b:Lnev;

    .line 28
    .line 29
    check-cast p0, Ljto;

    .line 30
    .line 31
    invoke-virtual {p0, v0}, Ljto;->h(Lnev;)V

    .line 32
    .line 33
    .line 34
    iget-object p1, p1, Lgxe;->b:Lxqm;

    .line 35
    .line 36
    sget-object v0, Lxqo;->c:Lxqo;

    .line 37
    .line 38
    invoke-virtual {p0, p1, v0}, Ljto;->g(Lxqm;Lxqo;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_1
    iget-object p0, p0, Ljma;->a:Ljava/lang/Object;

    .line 43
    .line 44
    sget-object p1, Lnev;->b:Lnev;

    .line 45
    .line 46
    check-cast p0, Ljrx;

    .line 47
    .line 48
    invoke-virtual {p0, p1}, Ljrx;->l(Lnev;)V

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_2
    iget-object p1, p1, Lgxe;->b:Lxqm;

    .line 53
    .line 54
    iget-object p0, p0, Ljma;->a:Ljava/lang/Object;

    .line 55
    .line 56
    check-cast p0, Ljmo;

    .line 57
    .line 58
    invoke-virtual {p0, p1}, Ljmo;->l(Lxqm;)V

    .line 59
    .line 60
    .line 61
    sget-object p1, Lnev;->b:Lnev;

    .line 62
    .line 63
    invoke-virtual {p0, p1}, Ljmo;->u(Lnev;)V

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_3
    iget-object p0, p0, Ljma;->a:Ljava/lang/Object;

    .line 68
    .line 69
    sget-object p1, Lnev;->b:Lnev;

    .line 70
    .line 71
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;

    .line 72
    .line 73
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->K(Lnev;)V

    .line 74
    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_4
    iget-object p0, p0, Ljma;->a:Ljava/lang/Object;

    .line 78
    .line 79
    sget-object p1, Lnev;->b:Lnev;

    .line 80
    .line 81
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;

    .line 82
    .line 83
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->J(Lnev;)V

    .line 84
    .line 85
    .line 86
    :goto_0
    return-void
.end method
