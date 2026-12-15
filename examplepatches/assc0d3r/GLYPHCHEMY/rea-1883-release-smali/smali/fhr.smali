.class public final Lfhr;
.super Lojv;
.source "PG"

# interfaces
.implements Lojl;


# static fields
.field public static final a:Lfhf;


# instance fields
.field private final b:Lrfe;

.field private c:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lfhf;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lfhr;->a:Lfhf;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lfhs;->a:Lfhs;

    .line 5
    .line 6
    sget-object v0, Lfhs;->b:Lomh;

    .line 7
    .line 8
    const/4 v1, 0x3

    .line 9
    invoke-static {v0, v1}, Lrfe;->e(Lomh;I)Lrfe;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iput-object v0, p0, Lfhr;->b:Lrfe;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method protected final c()V
    .locals 0

    .line 1
    iget-object p0, p0, Lfhr;->b:Lrfe;

    .line 2
    .line 3
    invoke-virtual {p0}, Lrfh;->close()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 1

    .line 1
    const-string v0, "editorInfo"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 7
    .line 8
    .line 9
    iput-boolean p3, p0, Lfhr;->c:Z

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    return p0
.end method

.method public final hp()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lfhr;->c:Z

    .line 3
    .line 4
    invoke-super {p0}, Lojv;->hp()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 1

    .line 1
    const-string v0, "editorInfo"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 7
    .line 8
    iput-boolean p2, p0, Lfhr;->c:Z

    .line 9
    .line 10
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 7

    .line 1
    const-string v0, "event"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1}, Lojj;->a()I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    const/16 v1, -0x280f

    .line 11
    .line 12
    if-ne v0, v1, :cond_1

    .line 13
    .line 14
    iget-object v0, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    iget-boolean v2, p0, Lfhr;->c:Z

    .line 20
    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    iget-object v2, p0, Lfhr;->b:Lrfe;

    .line 24
    .line 25
    invoke-static {v2, v0}, Lodi;->y(Lrfe;Landroid/view/inputmethod/EditorInfo;)Z

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    if-eqz v2, :cond_0

    .line 30
    .line 31
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    const-string v3, "sendImeActionKeyDown"

    .line 36
    .line 37
    invoke-static {v2, v3, v0}, Lodi;->w(Landroid/content/Context;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;)Z

    .line 38
    .line 39
    .line 40
    move-result v2

    .line 41
    if-eqz v2, :cond_0

    .line 42
    .line 43
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 44
    .line 45
    .line 46
    move-result-object v2

    .line 47
    invoke-static {v2, v0}, Lodi;->u(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 48
    .line 49
    .line 50
    move-result v2

    .line 51
    if-eqz v2, :cond_0

    .line 52
    .line 53
    invoke-static {v0}, Lodi;->a(Landroid/view/inputmethod/EditorInfo;)I

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    packed-switch v0, :pswitch_data_0

    .line 58
    .line 59
    .line 60
    goto :goto_0

    .line 61
    :pswitch_0
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    :cond_0
    :goto_0
    const/4 v0, 0x1

    .line 66
    if-eqz v1, :cond_2

    .line 67
    .line 68
    iget-wide v2, p1, Lojj;->j:J

    .line 69
    .line 70
    const-wide/16 v4, 0x0

    .line 71
    .line 72
    cmp-long v2, v2, v4

    .line 73
    .line 74
    if-lez v2, :cond_2

    .line 75
    .line 76
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    const-string v3, "IME_ACTION_KEY_DOWN"

    .line 81
    .line 82
    invoke-static {v2, v3}, Lodi;->g(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v2

    .line 86
    new-instance v3, Landroid/os/Bundle;

    .line 87
    .line 88
    invoke-direct {v3}, Landroid/os/Bundle;-><init>()V

    .line 89
    .line 90
    .line 91
    iget-wide v4, p1, Lojj;->j:J

    .line 92
    .line 93
    const-string v6, "downTimeMs"

    .line 94
    .line 95
    invoke-virtual {v3, v6, v4, v5}, Landroid/os/Bundle;->putLong(Ljava/lang/String;J)V

    .line 96
    .line 97
    .line 98
    const-string v4, "imeAction"

    .line 99
    .line 100
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 101
    .line 102
    .line 103
    move-result v1

    .line 104
    invoke-virtual {v3, v4, v1}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 105
    .line 106
    .line 107
    iget-wide v4, p1, Lojj;->j:J

    .line 108
    .line 109
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    invoke-static {p0}, Lpjh;->H(Loki;)Lpfg;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    invoke-interface {p0, v2, v3}, Lpfg;->A(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 118
    .line 119
    .line 120
    goto :goto_1

    .line 121
    :cond_1
    const/4 v0, 0x0

    .line 122
    :cond_2
    :goto_1
    return v0

    .line 123
    :pswitch_data_0
    .packed-switch 0x2
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
