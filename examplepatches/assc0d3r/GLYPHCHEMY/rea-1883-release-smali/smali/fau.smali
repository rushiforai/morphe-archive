.class public Lfau;
.super Ltol;
.source "PG"


# instance fields
.field private final a:Lfav;

.field private final l:Z


# direct methods
.method public constructor <init>(Landroid/content/Context;Lfav;ZI)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, p1, p2, v0, p4}, Ltol;-><init>(Landroid/content/Context;Ltom;Ljava/lang/String;I)V

    .line 3
    .line 4
    .line 5
    iput-object p2, p0, Lfau;->a:Lfav;

    .line 6
    .line 7
    iput-boolean p3, p0, Lfau;->l:Z

    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method protected final a(Lozm;Z)I
    .locals 2

    .line 1
    iget v0, p1, Lozm;->w:I

    .line 2
    .line 3
    add-int/lit8 v1, v0, -0x1

    .line 4
    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    packed-switch v1, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    :pswitch_0
    iget-object p2, p1, Lozm;->e:Lozl;

    .line 11
    .line 12
    sget-object v0, Lozl;->g:Lozl;

    .line 13
    .line 14
    if-ne p2, v0, :cond_1

    .line 15
    .line 16
    iget-object p0, p0, Lfau;->a:Lfav;

    .line 17
    .line 18
    iget p0, p0, Lfav;->a:I

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :pswitch_1
    const p0, 0x7f0e05a8

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :pswitch_2
    iget-object p0, p0, Lfau;->a:Lfav;

    .line 26
    .line 27
    iget p0, p0, Lfav;->f:I

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :pswitch_3
    iget-object p0, p0, Lfau;->a:Lfav;

    .line 31
    .line 32
    if-eqz p2, :cond_0

    .line 33
    .line 34
    iget p0, p0, Lfav;->h:I

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    iget p0, p0, Lfav;->g:I

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :pswitch_4
    iget-object p0, p0, Lfau;->a:Lfav;

    .line 41
    .line 42
    iget p0, p0, Lfav;->e:I

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :pswitch_5
    iget-object p0, p0, Lfau;->a:Lfav;

    .line 46
    .line 47
    iget p0, p0, Lfav;->d:I

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :pswitch_6
    iget-object p0, p0, Lfau;->a:Lfav;

    .line 51
    .line 52
    iget p0, p0, Lfav;->c:I

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :pswitch_7
    iget-object p0, p0, Lfau;->a:Lfav;

    .line 56
    .line 57
    iget p0, p0, Lfav;->b:I

    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_1
    iget-boolean p1, p1, Lozm;->g:Z

    .line 61
    .line 62
    if-eqz p1, :cond_2

    .line 63
    .line 64
    iget-boolean p1, p0, Lfau;->l:Z

    .line 65
    .line 66
    if-eqz p1, :cond_2

    .line 67
    .line 68
    iget-object p0, p0, Lfau;->a:Lfav;

    .line 69
    .line 70
    iget p0, p0, Lfav;->l:I

    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_2
    iget-object p0, p0, Lfau;->a:Lfav;

    .line 74
    .line 75
    iget p0, p0, Lfav;->k:I

    .line 76
    .line 77
    :goto_0
    return p0

    .line 78
    :cond_3
    const/4 p0, 0x0

    .line 79
    throw p0

    .line 80
    nop

    .line 81
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_5
        :pswitch_4
        :pswitch_0
        :pswitch_0
        :pswitch_3
        :pswitch_2
        :pswitch_1
    .end packed-switch
.end method

.method protected final b(Lozm;)Ljava/lang/String;
    .locals 2

    .line 1
    iget v0, p1, Lozm;->w:I

    .line 2
    .line 3
    const/16 v1, 0xb

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    iget-object v0, p1, Lozm;->a:Ljava/lang/CharSequence;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Ltol;->c:Landroid/content/Context;

    .line 12
    .line 13
    const/4 p1, 0x1

    .line 14
    new-array p1, p1, [Ljava/lang/Object;

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    aput-object v0, p1, v1

    .line 18
    .line 19
    const v0, 0x7f140aef

    .line 20
    .line 21
    .line 22
    invoke-virtual {p0, v0, p1}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    invoke-super {p0, p1}, Ltol;->b(Lozm;)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    :goto_0
    return-object p0
.end method

.method protected c(Lqgs;Lqea;ILozm;ZI)V
    .locals 0

    .line 1
    invoke-super/range {p0 .. p6}, Ltol;->c(Lqgs;Lqea;ILozm;ZI)V

    .line 2
    .line 3
    .line 4
    return-void
.end method
