.class final Lpdm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnLayoutChangeListener;


# instance fields
.field final synthetic a:Lpdn;

.field private b:I


# direct methods
.method public constructor <init>(Lpdn;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpdm;->a:Lpdn;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final onLayoutChange(Landroid/view/View;IIIIIIII)V
    .locals 0

    .line 1
    iget-object p1, p0, Lpdm;->a:Lpdn;

    .line 2
    .line 3
    iget-object p2, p1, Lpdn;->b:Landroid/view/View;

    .line 4
    .line 5
    if-eqz p2, :cond_1

    .line 6
    .line 7
    iget p3, p0, Lpdm;->b:I

    .line 8
    .line 9
    invoke-virtual {p2}, Landroid/view/View;->getHeight()I

    .line 10
    .line 11
    .line 12
    move-result p2

    .line 13
    iput p2, p0, Lpdm;->b:I

    .line 14
    .line 15
    if-eqz p3, :cond_0

    .line 16
    .line 17
    sub-int/2addr p9, p7

    .line 18
    if-nez p9, :cond_1

    .line 19
    .line 20
    :cond_0
    if-lez p2, :cond_1

    .line 21
    .line 22
    iget-object p0, p1, Lpdn;->d:[I

    .line 23
    .line 24
    invoke-virtual {p1, p0}, Lpdn;->b([I)V

    .line 25
    .line 26
    .line 27
    iget-object p0, p1, Lpdn;->b:Landroid/view/View;

    .line 28
    .line 29
    if-eqz p0, :cond_1

    .line 30
    .line 31
    iget-object p1, p1, Lpdn;->a:Landroid/view/View$OnLayoutChangeListener;

    .line 32
    .line 33
    invoke-virtual {p0, p1}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 34
    .line 35
    .line 36
    :cond_1
    return-void
.end method
