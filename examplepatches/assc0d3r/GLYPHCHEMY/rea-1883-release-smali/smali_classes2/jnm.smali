.class public final Ljnm;
.super Lndy;
.source "PG"


# instance fields
.field public a:Z

.field final synthetic b:Landroid/view/inputmethod/EditorInfo;

.field public final synthetic c:Ljnn;


# direct methods
.method public constructor <init>(Ljnn;Landroid/view/inputmethod/EditorInfo;)V
    .locals 0

    .line 1
    iput-object p2, p0, Ljnm;->b:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljnm;->c:Ljnn;

    .line 7
    .line 8
    const-string p1, "CameraPermissionRationale"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Lndy;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method protected final a(Lndr;)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Ljnm;->a:Z

    .line 3
    .line 4
    const/4 v1, 0x1

    .line 5
    invoke-interface {p1, v1}, Lndr;->s(Z)V

    .line 6
    .line 7
    .line 8
    invoke-interface {p1, v0}, Lndr;->m(Z)V

    .line 9
    .line 10
    .line 11
    invoke-interface {p1}, Lndr;->k()V

    .line 12
    .line 13
    .line 14
    const v0, 0x7f140151

    .line 15
    .line 16
    .line 17
    invoke-interface {p1, v0}, Lndr;->B(I)V

    .line 18
    .line 19
    .line 20
    const v0, 0x7f140150

    .line 21
    .line 22
    .line 23
    invoke-interface {p1, v0}, Lndr;->v(I)V

    .line 24
    .line 25
    .line 26
    iget-object v0, p0, Ljnm;->b:Landroid/view/inputmethod/EditorInfo;

    .line 27
    .line 28
    new-instance v1, Lhwg;

    .line 29
    .line 30
    const/4 v2, 0x6

    .line 31
    invoke-direct {v1, p0, v0, v2}, Lhwg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    const p0, 0x7f14014f

    .line 35
    .line 36
    .line 37
    invoke-interface {p1, p0, v1}, Lndr;->A(ILandroid/content/DialogInterface$OnClickListener;)V

    .line 38
    .line 39
    .line 40
    const p0, 0x7f1404eb

    .line 41
    .line 42
    .line 43
    sget-object v0, Lndr;->d:Landroid/content/DialogInterface$OnClickListener;

    .line 44
    .line 45
    invoke-interface {p1, p0, v0}, Lndr;->z(ILandroid/content/DialogInterface$OnClickListener;)V

    .line 46
    .line 47
    .line 48
    return-void
.end method

.method protected final b(Landroid/app/Dialog;)V
    .locals 4

    .line 1
    sget-object p1, Ljnn;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Lxhd;

    .line 8
    .line 9
    const/16 v0, 0x85

    .line 10
    .line 11
    const-string v1, "CameraPermissionsManager.java"

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/libs/search/ocr/CameraPermissionsManager$1"

    .line 14
    .line 15
    const-string v3, "onShow"

    .line 16
    .line 17
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    check-cast p1, Lxhd;

    .line 22
    .line 23
    const-string v0, "Camera permission dialog displayed"

    .line 24
    .line 25
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sget-object p1, Ljow;->o:Ljow;

    .line 29
    .line 30
    const/4 v0, 0x1

    .line 31
    new-array v0, v0, [Ljava/lang/Object;

    .line 32
    .line 33
    sget-object v1, Ljox;->a:Ljox;

    .line 34
    .line 35
    const/4 v2, 0x0

    .line 36
    aput-object v1, v0, v2

    .line 37
    .line 38
    iget-object p0, p0, Ljnm;->c:Ljnn;

    .line 39
    .line 40
    iget-object p0, p0, Ljnn;->e:Lqhw;

    .line 41
    .line 42
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    return-void
.end method

.method protected final c(Landroid/app/Dialog;)V
    .locals 4

    .line 1
    sget-object p1, Ljnn;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Lxhd;

    .line 8
    .line 9
    const/16 v0, 0x8d

    .line 10
    .line 11
    const-string v1, "CameraPermissionsManager.java"

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/libs/search/ocr/CameraPermissionsManager$1"

    .line 14
    .line 15
    const-string v3, "onDismiss"

    .line 16
    .line 17
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    check-cast p1, Lxhd;

    .line 22
    .line 23
    const-string v0, "Camera permission dialog dismissed"

    .line 24
    .line 25
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object p1, p0, Ljnm;->c:Ljnn;

    .line 29
    .line 30
    iget-object v0, p1, Ljnn;->f:Lndy;

    .line 31
    .line 32
    if-eqz v0, :cond_0

    .line 33
    .line 34
    invoke-virtual {v0}, Lndy;->h()V

    .line 35
    .line 36
    .line 37
    const/4 v0, 0x0

    .line 38
    iput-object v0, p1, Ljnn;->f:Lndy;

    .line 39
    .line 40
    :cond_0
    iget-boolean p0, p0, Ljnm;->a:Z

    .line 41
    .line 42
    if-nez p0, :cond_1

    .line 43
    .line 44
    iget-object p0, p1, Ljnn;->g:Ljob;

    .line 45
    .line 46
    sget-object p1, Ljob;->a:Lxhg;

    .line 47
    .line 48
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    check-cast p1, Lxhd;

    .line 53
    .line 54
    const/16 v0, 0x9a

    .line 55
    .line 56
    const-string v1, "OcrCaptureExtension.java"

    .line 57
    .line 58
    const-string v2, "com/google/android/apps/inputmethod/libs/search/ocr/OcrCaptureExtension"

    .line 59
    .line 60
    const-string v3, "onPermissionDismissed"

    .line 61
    .line 62
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    check-cast p1, Lxhd;

    .line 67
    .line 68
    const-string v0, "onPermissionDismissed()"

    .line 69
    .line 70
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    iget-object p0, p0, Ljob;->b:Ljok;

    .line 74
    .line 75
    if-eqz p0, :cond_1

    .line 76
    .line 77
    invoke-virtual {p0}, Ljok;->i()V

    .line 78
    .line 79
    .line 80
    :cond_1
    return-void
.end method
