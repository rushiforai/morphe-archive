.class Lhaodh/ReaderNotice$1;
.super Ljava/lang/Object;
.source "ReaderNotice.java"

# interfaces
.implements Ljava/lang/Runnable;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lhaodh/ReaderNotice;->failed(Landroid/content/Context;)V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic val$context:Landroid/content/Context;


# direct methods
.method constructor <init>(Landroid/content/Context;)V
    .locals 0
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()V"
        }
    .end annotation

    .line 8
    iput-object p1, p0, Lhaodh/ReaderNotice$1;->val$context:Landroid/content/Context;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public run()V
    .locals 3

    .line 10
    iget-object v0, p0, Lhaodh/ReaderNotice$1;->val$context:Landroid/content/Context;

    const-string v1, "Bi\u00ean t\u1eadp AI ch\u01b0a th\u00e0nh c\u00f4ng. \u0110\u00e3 gi\u1eef nguy\u00ean b\u1ea3n g\u1ed1c; b\u1ea1n c\u00f3 th\u1ec3 th\u1eed l\u1ea1i."

    const/4 v2, 0x1

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    .line 11
    return-void
.end method
