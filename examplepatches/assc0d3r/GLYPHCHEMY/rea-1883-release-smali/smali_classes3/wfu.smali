.class public final synthetic Lwfu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Lwfo;


# direct methods
.method public synthetic constructor <init>(Lwfo;I)V
    .locals 0

    .line 1
    iput p2, p0, Lwfu;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lwfu;->a:Lwfo;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 3

    .line 1
    iget p1, p0, Lwfu;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lwfu;->a:Lwfo;

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    check-cast p0, Lwfj;

    .line 8
    .line 9
    invoke-virtual {p0}, Lwfj;->m()V

    .line 10
    .line 11
    .line 12
    goto :goto_1

    .line 13
    :cond_0
    move-object p1, p0

    .line 14
    check-cast p1, Lwfv;

    .line 15
    .line 16
    iget-object v0, p1, Lwfv;->a:Landroid/widget/EditText;

    .line 17
    .line 18
    if-eqz v0, :cond_3

    .line 19
    .line 20
    invoke-virtual {v0}, Landroid/widget/EditText;->getSelectionEnd()I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    invoke-virtual {p1}, Lwfv;->k()Z

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    if-eqz v1, :cond_1

    .line 29
    .line 30
    iget-object v1, p1, Lwfv;->a:Landroid/widget/EditText;

    .line 31
    .line 32
    const/4 v2, 0x0

    .line 33
    invoke-virtual {v1, v2}, Landroid/widget/EditText;->setTransformationMethod(Landroid/text/method/TransformationMethod;)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    iget-object v1, p1, Lwfv;->a:Landroid/widget/EditText;

    .line 38
    .line 39
    invoke-static {}, Landroid/text/method/PasswordTransformationMethod;->getInstance()Landroid/text/method/PasswordTransformationMethod;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    invoke-virtual {v1, v2}, Landroid/widget/EditText;->setTransformationMethod(Landroid/text/method/TransformationMethod;)V

    .line 44
    .line 45
    .line 46
    :goto_0
    if-ltz v0, :cond_2

    .line 47
    .line 48
    iget-object p1, p1, Lwfv;->a:Landroid/widget/EditText;

    .line 49
    .line 50
    invoke-virtual {p1, v0}, Landroid/widget/EditText;->setSelection(I)V

    .line 51
    .line 52
    .line 53
    :cond_2
    invoke-virtual {p0}, Lwfo;->x()V

    .line 54
    .line 55
    .line 56
    :cond_3
    :goto_1
    return-void
.end method
