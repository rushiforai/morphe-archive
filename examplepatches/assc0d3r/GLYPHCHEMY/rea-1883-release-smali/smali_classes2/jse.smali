.class public final Ljse;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroid/widget/TextView;

.field public final b:Landroid/widget/TextView;

.field public final c:Ldis;

.field private final d:Ljava/lang/String;

.field private final e:Ljava/lang/String;

.field private final f:Lcom/google/android/material/button/MaterialButton;


# direct methods
.method public constructor <init>(Landroid/view/View;Ldis;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Ljse;->c:Ldis;

    .line 5
    .line 6
    const p2, 0x7f0b00ee

    .line 7
    .line 8
    .line 9
    invoke-static {p1, p2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    check-cast p2, Lcom/google/android/material/button/MaterialButton;

    .line 14
    .line 15
    iput-object p2, p0, Ljse;->f:Lcom/google/android/material/button/MaterialButton;

    .line 16
    .line 17
    const p2, 0x7f0b28ff

    .line 18
    .line 19
    .line 20
    invoke-static {p1, p2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 21
    .line 22
    .line 23
    move-result-object p2

    .line 24
    check-cast p2, Landroid/widget/TextView;

    .line 25
    .line 26
    iput-object p2, p0, Ljse;->a:Landroid/widget/TextView;

    .line 27
    .line 28
    const p2, 0x7f0b28f8

    .line 29
    .line 30
    .line 31
    invoke-static {p1, p2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 32
    .line 33
    .line 34
    move-result-object p2

    .line 35
    check-cast p2, Landroid/widget/TextView;

    .line 36
    .line 37
    iput-object p2, p0, Ljse;->b:Landroid/widget/TextView;

    .line 38
    .line 39
    invoke-virtual {p1}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    const p2, 0x7f140dab

    .line 44
    .line 45
    .line 46
    invoke-virtual {p1, p2}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object p2

    .line 50
    iput-object p2, p0, Ljse;->d:Ljava/lang/String;

    .line 51
    .line 52
    const p2, 0x7f140dac

    .line 53
    .line 54
    .line 55
    invoke-virtual {p1, p2}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    iput-object p1, p0, Ljse;->e:Ljava/lang/String;

    .line 60
    .line 61
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;ZLjava/util/function/BiConsumer;)V
    .locals 2

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    const v0, 0x7f080442

    .line 4
    .line 5
    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const v0, 0x7f080401

    .line 8
    .line 9
    .line 10
    :goto_0
    iget-object v1, p0, Ljse;->f:Lcom/google/android/material/button/MaterialButton;

    .line 11
    .line 12
    invoke-virtual {v1, v0}, Lcom/google/android/material/button/MaterialButton;->p(I)V

    .line 13
    .line 14
    .line 15
    if-eqz p2, :cond_1

    .line 16
    .line 17
    iget-object v0, p0, Ljse;->e:Ljava/lang/String;

    .line 18
    .line 19
    goto :goto_1

    .line 20
    :cond_1
    iget-object v0, p0, Ljse;->d:Ljava/lang/String;

    .line 21
    .line 22
    :goto_1
    invoke-virtual {v1, v0}, Lcom/google/android/material/button/MaterialButton;->setText(Ljava/lang/CharSequence;)V

    .line 23
    .line 24
    .line 25
    if-eqz p2, :cond_2

    .line 26
    .line 27
    iget-object v0, p0, Ljse;->e:Ljava/lang/String;

    .line 28
    .line 29
    goto :goto_2

    .line 30
    :cond_2
    iget-object v0, p0, Ljse;->d:Ljava/lang/String;

    .line 31
    .line 32
    :goto_2
    invoke-static {v1, v0}, Ltrw;->x(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 33
    .line 34
    .line 35
    new-instance v0, Ljsd;

    .line 36
    .line 37
    invoke-direct {v0, p0, p1, p2, p3}, Ljsd;-><init>(Ljse;Ljava/lang/Object;ZLjava/util/function/BiConsumer;)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {v1, v0}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 41
    .line 42
    .line 43
    return-void
.end method
