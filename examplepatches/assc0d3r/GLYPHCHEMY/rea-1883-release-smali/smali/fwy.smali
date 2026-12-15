.class public final Lfwy;
.super Lpgl;
.source "PG"


# instance fields
.field final synthetic a:Lyrk;


# direct methods
.method public constructor <init>(Lyrk;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfwy;->a:Lyrk;

    .line 5
    .line 6
    invoke-direct {p0}, Lpgl;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Lpfx;)V
    .locals 6

    .line 1
    iget-object p0, p0, Lfwy;->a:Lyrk;

    .line 2
    .line 3
    iget v0, p0, Lyrk;->a:I

    .line 4
    .line 5
    invoke-virtual {p1}, Lpfx;->p()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/4 v2, 0x1

    .line 10
    if-eqz v1, :cond_3

    .line 11
    .line 12
    invoke-virtual {p1}, Lpfx;->l()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    const/4 v0, 0x3

    .line 19
    goto :goto_1

    .line 20
    :cond_0
    invoke-virtual {p1}, Lpfx;->m()Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-eqz v1, :cond_1

    .line 25
    .line 26
    const/4 v0, 0x4

    .line 27
    goto :goto_1

    .line 28
    :cond_1
    invoke-virtual {p1}, Lpfx;->n()Z

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    if-nez v1, :cond_2

    .line 33
    .line 34
    const/4 v0, 0x5

    .line 35
    goto :goto_1

    .line 36
    :cond_2
    add-int/lit8 v1, v0, -0x1

    .line 37
    .line 38
    if-eqz v0, :cond_6

    .line 39
    .line 40
    const/4 v3, 0x6

    .line 41
    const/4 v4, 0x7

    .line 42
    const/4 v5, 0x2

    .line 43
    packed-switch v1, :pswitch_data_0

    .line 44
    .line 45
    .line 46
    :cond_3
    move v0, v2

    .line 47
    goto :goto_1

    .line 48
    :pswitch_0
    iget-object v0, p1, Lpfx;->b:Lpgc;

    .line 49
    .line 50
    invoke-static {v0}, Lpgc;->d(Lpgc;)Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    if-eq v2, v0, :cond_4

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :pswitch_1
    iget-object v0, p1, Lpfx;->b:Lpgc;

    .line 58
    .line 59
    invoke-static {v0}, Lpgc;->c(Lpgc;)Z

    .line 60
    .line 61
    .line 62
    move-result v1

    .line 63
    if-nez v1, :cond_5

    .line 64
    .line 65
    iget-object v1, v0, Lpgc;->i:Lpgb;

    .line 66
    .line 67
    invoke-static {v1}, Lpgc;->b(Lpgb;)Z

    .line 68
    .line 69
    .line 70
    move-result v1

    .line 71
    if-nez v1, :cond_5

    .line 72
    .line 73
    invoke-static {v0}, Lpgc;->d(Lpgc;)Z

    .line 74
    .line 75
    .line 76
    move-result v0

    .line 77
    if-eq v2, v0, :cond_4

    .line 78
    .line 79
    :goto_0
    move v0, v3

    .line 80
    goto :goto_1

    .line 81
    :cond_4
    move v0, v4

    .line 82
    goto :goto_1

    .line 83
    :cond_5
    :pswitch_2
    move v0, v5

    .line 84
    :goto_1
    :pswitch_3
    invoke-virtual {p0, v0, p1}, Lyrk;->d(ILpfx;)V

    .line 85
    .line 86
    .line 87
    return-void

    .line 88
    :cond_6
    const/4 p0, 0x0

    .line 89
    throw p0

    .line 90
    nop

    .line 91
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_2
        :pswitch_3
        :pswitch_1
        :pswitch_2
        :pswitch_1
        :pswitch_3
        :pswitch_0
    .end packed-switch
.end method

.method public final d()V
    .locals 3

    .line 1
    iget-object p0, p0, Lfwy;->a:Lyrk;

    .line 2
    .line 3
    iget v0, p0, Lyrk;->a:I

    .line 4
    .line 5
    const/4 v1, 0x7

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    const/4 v2, 0x5

    .line 9
    if-eq v0, v2, :cond_0

    .line 10
    .line 11
    const/4 v2, 0x3

    .line 12
    if-eq v0, v2, :cond_0

    .line 13
    .line 14
    const/4 v1, 0x1

    .line 15
    :cond_0
    const/4 v0, 0x0

    .line 16
    invoke-virtual {p0, v1, v0}, Lyrk;->d(ILpfx;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method
