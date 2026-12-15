.class public abstract Ljnp;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljnp;->a:Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;

    .line 5
    .line 6
    return-void
.end method

.method public static synthetic b(Lomh;)Z
    .locals 0

    .line 1
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Ljava/lang/Boolean;

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    invoke-static {}, Lskm;->j()Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-nez p0, :cond_0

    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p0, 0x0

    .line 22
    :goto_0
    return p0
.end method


# virtual methods
.method public abstract a(Landroid/graphics/Canvas;)V
.end method
