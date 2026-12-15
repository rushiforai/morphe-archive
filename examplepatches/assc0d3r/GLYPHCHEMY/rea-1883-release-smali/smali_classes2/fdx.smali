.class public final Lfdx;
.super Lndy;
.source "PG"


# instance fields
.field public final synthetic a:Lfdz;


# direct methods
.method public constructor <init>(Lfdz;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfdx;->a:Lfdz;

    .line 5
    .line 6
    const-string p1, "ClearDictionary"

    .line 7
    .line 8
    invoke-direct {p0, p1}, Lndy;-><init>(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method protected final a(Lndr;)V
    .locals 1

    .line 1
    const p0, 0x7f140b6d

    .line 2
    .line 3
    .line 4
    invoke-interface {p1, p0}, Lndr;->B(I)V

    .line 5
    .line 6
    .line 7
    const p0, 0x7f0e0699

    .line 8
    .line 9
    .line 10
    invoke-interface {p1, p0}, Lndr;->D(I)V

    .line 11
    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    invoke-interface {p1, p0}, Lndr;->n(Z)V

    .line 15
    .line 16
    .line 17
    const p0, 0x7f1404eb

    .line 18
    .line 19
    .line 20
    sget-object v0, Lndr;->c:Landroid/content/DialogInterface$OnClickListener;

    .line 21
    .line 22
    invoke-interface {p1, p0, v0}, Lndr;->z(ILandroid/content/DialogInterface$OnClickListener;)V

    .line 23
    .line 24
    .line 25
    const p0, 0x7f1404fb

    .line 26
    .line 27
    .line 28
    sget-object v0, Lndr;->d:Landroid/content/DialogInterface$OnClickListener;

    .line 29
    .line 30
    invoke-interface {p1, p0, v0}, Lndr;->A(ILandroid/content/DialogInterface$OnClickListener;)V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method protected final b(Landroid/app/Dialog;)V
    .locals 7

    .line 1
    const v0, 0x7f0b015b

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, v0}, Landroid/app/Dialog;->findViewById(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    move-object v3, v0

    .line 9
    check-cast v3, Landroid/widget/TextView;

    .line 10
    .line 11
    sget-object v0, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 12
    .line 13
    iget-object v1, p0, Lfdx;->a:Lfdz;

    .line 14
    .line 15
    iget v1, v1, Lfdz;->d:I

    .line 16
    .line 17
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    const/4 v2, 0x1

    .line 22
    new-array v2, v2, [Ljava/lang/Object;

    .line 23
    .line 24
    const/4 v4, 0x0

    .line 25
    aput-object v1, v2, v4

    .line 26
    .line 27
    const-string v1, "%04d"

    .line 28
    .line 29
    invoke-static {v0, v1, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-virtual {v3, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 34
    .line 35
    .line 36
    const v0, 0x7f0b03f4

    .line 37
    .line 38
    .line 39
    invoke-virtual {p1, v0}, Landroid/app/Dialog;->findViewById(I)Landroid/view/View;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    move-object v2, v0

    .line 44
    check-cast v2, Landroid/widget/EditText;

    .line 45
    .line 46
    const/4 v0, -0x1

    .line 47
    invoke-static {p1, v0}, Lppj;->u(Landroid/app/Dialog;I)Landroid/widget/Button;

    .line 48
    .line 49
    .line 50
    move-result-object v6

    .line 51
    new-instance v0, Lfdn;

    .line 52
    .line 53
    const/4 v5, 0x2

    .line 54
    move-object v1, p0

    .line 55
    move-object v4, p1

    .line 56
    invoke-direct/range {v0 .. v5}, Lfdn;-><init>(Lfdx;Landroid/widget/EditText;Landroid/widget/TextView;Landroid/app/Dialog;I)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {v6, v0}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 60
    .line 61
    .line 62
    return-void
.end method
