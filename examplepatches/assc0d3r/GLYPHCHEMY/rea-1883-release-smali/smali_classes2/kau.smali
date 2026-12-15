.class final Lkau;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final h:Lomh;


# instance fields
.field public a:Landroid/os/CancellationSignal;

.field public b:Lpfg;

.field public c:Z

.field public d:J

.field public final e:Ljava/util/function/Consumer;

.field public final f:Lqhw;

.field public g:I

.field private final i:Ljava/lang/CharSequence;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "suppress_selection_change_after_insert_mode"

    .line 2
    .line 3
    const-wide/16 v1, 0x12c

    .line 4
    .line 5
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Lkau;->h:Lomh;

    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Ljava/util/function/Consumer;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Lkau;->f:Lqhw;

    .line 5
    .line 6
    iput-object p3, p0, Lkau;->e:Ljava/util/function/Consumer;

    .line 7
    .line 8
    const/4 p2, 0x1

    .line 9
    iput p2, p0, Lkau;->g:I

    .line 10
    .line 11
    const-string p2, "                                                        "

    .line 12
    .line 13
    invoke-static {p2}, Landroid/text/SpannableStringBuilder;->valueOf(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    new-instance p3, Landroid/text/style/BackgroundColorSpan;

    .line 18
    .line 19
    const v0, 0x106003f

    .line 20
    .line 21
    .line 22
    invoke-virtual {p1, v0}, Landroid/content/Context;->getColor(I)I

    .line 23
    .line 24
    .line 25
    move-result p1

    .line 26
    const v0, 0xffffff

    .line 27
    .line 28
    .line 29
    and-int/2addr p1, v0

    .line 30
    const/high16 v0, 0x1e000000

    .line 31
    .line 32
    or-int/2addr p1, v0

    .line 33
    invoke-direct {p3, p1}, Landroid/text/style/BackgroundColorSpan;-><init>(I)V

    .line 34
    .line 35
    .line 36
    const/16 p1, 0x38

    .line 37
    .line 38
    const/16 v0, 0x112

    .line 39
    .line 40
    const/4 v1, 0x0

    .line 41
    invoke-virtual {p2, p3, v1, p1, v0}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 42
    .line 43
    .line 44
    iput-object p2, p0, Lkau;->i:Ljava/lang/CharSequence;

    .line 45
    .line 46
    return-void
.end method


# virtual methods
.method final a(Lpfx;)Z
    .locals 12

    .line 1
    iget-boolean v0, p0, Lkau;->c:Z

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object p1, p1, Lpfx;->b:Lpgc;

    .line 8
    .line 9
    invoke-static {p1}, Lpgc;->c(Lpgc;)Z

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    if-nez p1, :cond_4

    .line 14
    .line 15
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 16
    .line 17
    .line 18
    move-result-wide v3

    .line 19
    iget-wide p0, p0, Lkau;->d:J

    .line 20
    .line 21
    sub-long/2addr v3, p0

    .line 22
    sget-object p0, Lkau;->h:Lomh;

    .line 23
    .line 24
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Ljava/lang/Long;

    .line 29
    .line 30
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 31
    .line 32
    .line 33
    move-result-wide p0

    .line 34
    cmp-long p0, v3, p0

    .line 35
    .line 36
    if-lez p0, :cond_4

    .line 37
    .line 38
    goto :goto_1

    .line 39
    :cond_0
    iget-object v0, p1, Lpfx;->b:Lpgc;

    .line 40
    .line 41
    invoke-static {v0}, Lpgc;->c(Lpgc;)Z

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    iget v3, p0, Lkau;->g:I

    .line 46
    .line 47
    const/4 v4, 0x0

    .line 48
    const/4 v5, 0x3

    .line 49
    if-nez v0, :cond_2

    .line 50
    .line 51
    const/4 v0, 0x2

    .line 52
    if-ne v3, v0, :cond_1

    .line 53
    .line 54
    invoke-virtual {p1}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    const-string v0, "                                                        "

    .line 63
    .line 64
    invoke-virtual {p1, v0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 65
    .line 66
    .line 67
    move-result p1

    .line 68
    if-eqz p1, :cond_1

    .line 69
    .line 70
    iget-object p1, p0, Lkau;->b:Lpfg;

    .line 71
    .line 72
    invoke-interface {p1}, Lpfg;->n()V

    .line 73
    .line 74
    .line 75
    iget-object v6, p0, Lkau;->b:Lpfg;

    .line 76
    .line 77
    const/4 v10, 0x1

    .line 78
    const/4 v11, 0x0

    .line 79
    const/16 v7, 0x38

    .line 80
    .line 81
    const/4 v8, 0x0

    .line 82
    const-string v9, ""

    .line 83
    .line 84
    invoke-interface/range {v6 .. v11}, Lpfg;->g(IILjava/lang/CharSequence;ZZ)Z

    .line 85
    .line 86
    .line 87
    iget-object p1, p0, Lkau;->b:Lpfg;

    .line 88
    .line 89
    iget-object v0, p0, Lkau;->i:Ljava/lang/CharSequence;

    .line 90
    .line 91
    invoke-interface {p1, v0, v2, v4}, Lpfg;->E(Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    iget-object p1, p0, Lkau;->b:Lpfg;

    .line 95
    .line 96
    invoke-interface {p1}, Lpfg;->u()V

    .line 97
    .line 98
    .line 99
    iput v5, p0, Lkau;->g:I

    .line 100
    .line 101
    goto :goto_0

    .line 102
    :cond_1
    iget p1, p0, Lkau;->g:I

    .line 103
    .line 104
    if-ne p1, v5, :cond_4

    .line 105
    .line 106
    iget-object p1, p0, Lkau;->a:Landroid/os/CancellationSignal;

    .line 107
    .line 108
    if-eqz p1, :cond_4

    .line 109
    .line 110
    iput v1, p0, Lkau;->g:I

    .line 111
    .line 112
    goto :goto_1

    .line 113
    :cond_2
    if-ne v3, v5, :cond_4

    .line 114
    .line 115
    iget-object v0, p0, Lkau;->a:Landroid/os/CancellationSignal;

    .line 116
    .line 117
    if-eqz v0, :cond_4

    .line 118
    .line 119
    invoke-virtual {v0}, Landroid/os/CancellationSignal;->isCanceled()Z

    .line 120
    .line 121
    .line 122
    move-result v0

    .line 123
    if-nez v0, :cond_4

    .line 124
    .line 125
    invoke-virtual {p1}, Lpfx;->l()Z

    .line 126
    .line 127
    .line 128
    move-result v0

    .line 129
    if-eqz v0, :cond_3

    .line 130
    .line 131
    invoke-virtual {p1}, Lpfx;->g()Ljava/lang/CharSequence;

    .line 132
    .line 133
    .line 134
    move-result-object p1

    .line 135
    iget-object p0, p0, Lkau;->i:Ljava/lang/CharSequence;

    .line 136
    .line 137
    invoke-static {p1, p0}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 138
    .line 139
    .line 140
    goto :goto_0

    .line 141
    :cond_3
    iget-object p1, p0, Lkau;->b:Lpfg;

    .line 142
    .line 143
    iget-object p0, p0, Lkau;->i:Ljava/lang/CharSequence;

    .line 144
    .line 145
    invoke-interface {p1, p0, v2, v4}, Lpfg;->E(Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 146
    .line 147
    .line 148
    :cond_4
    :goto_0
    move v1, v2

    .line 149
    :goto_1
    return v1
.end method
