.class public final Ljnn;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lqte;

.field public final d:Lndt;

.field public final e:Lqhw;

.field public f:Lndy;

.field public final g:Ljob;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/ocr/CameraPermissionsManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljnn;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljob;Lndt;Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljnn;->b:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Ljnn;->g:Ljob;

    .line 7
    .line 8
    invoke-static {p1}, Lqte;->e(Landroid/content/Context;)Lqte;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    iput-object p1, p0, Ljnn;->c:Lqte;

    .line 13
    .line 14
    iput-object p3, p0, Ljnn;->d:Lndt;

    .line 15
    .line 16
    iput-object p4, p0, Ljnn;->e:Lqhw;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/inputmethod/EditorInfo;)Z
    .locals 2

    .line 1
    new-instance v0, Lqsw;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lqsw;-><init>(Ljnn;)V

    .line 4
    .line 5
    .line 6
    const-string v1, "android.permission.CAMERA"

    .line 7
    .line 8
    filled-new-array {v1}, [Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    iget-object p0, p0, Ljnn;->c:Lqte;

    .line 13
    .line 14
    invoke-virtual {p0, p1, v0, v1}, Lqte;->n(Landroid/view/inputmethod/EditorInfo;Lqtd;[Ljava/lang/String;)Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method
