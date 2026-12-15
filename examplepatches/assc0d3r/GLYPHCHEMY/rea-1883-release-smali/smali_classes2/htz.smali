.class public final Lhtz;
.super Lhuc;
.source "PG"


# static fields
.field public static final synthetic k:I

.field private static final l:Lxhg;

.field private static final m:Lj$/time/Duration;


# instance fields
.field public final a:Lqzm;

.field public final b:Lhve;

.field public final c:Lqhw;

.field public d:Lrco;

.field public final e:Lqpl;

.field public f:Z

.field public g:Lnaf;

.field public h:Lrmo;

.field public final i:Lhue;

.field public final j:Lacjv;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/accesspoint/JarvisAccessPointAnimationController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhtz;->l:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x7

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lhtz;->m:Lj$/time/Duration;

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Lacjv;Landroid/content/Context;Lacjv;Lqhw;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lhuc;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lhtz;->f:Z

    .line 6
    .line 7
    new-instance v0, Lhue;

    .line 8
    .line 9
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    iput-object v0, p0, Lhtz;->i:Lhue;

    .line 13
    .line 14
    iput-object p1, p0, Lhtz;->j:Lacjv;

    .line 15
    .line 16
    invoke-static {p2}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    iput-object p1, p0, Lhtz;->a:Lqzm;

    .line 21
    .line 22
    iput-object p4, p0, Lhtz;->c:Lqhw;

    .line 23
    .line 24
    new-instance p1, Lhve;

    .line 25
    .line 26
    invoke-direct {p1, p2, p3}, Lhve;-><init>(Landroid/content/Context;Lacjv;)V

    .line 27
    .line 28
    .line 29
    iput-object p1, p0, Lhtz;->b:Lhve;

    .line 30
    .line 31
    new-instance p1, Lhod;

    .line 32
    .line 33
    const/4 p2, 0x2

    .line 34
    invoke-direct {p1, p0, p2}, Lhod;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    iput-object p1, p0, Lhtz;->e:Lqpl;

    .line 38
    .line 39
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 40
    .line 41
    .line 42
    move-result-object p2

    .line 43
    const-class p3, Liuu;

    .line 44
    .line 45
    sget-object p4, Lnqi;->b:Lnqi;

    .line 46
    .line 47
    invoke-virtual {p2, p1, p3, p4}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 48
    .line 49
    .line 50
    const-class p1, Lhud;

    .line 51
    .line 52
    sget-object p2, Lnqi;->a:Lnqi;

    .line 53
    .line 54
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 55
    .line 56
    .line 57
    move-result-object p3

    .line 58
    invoke-virtual {p3, p0, p1, p2}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 59
    .line 60
    .line 61
    return-void
.end method

.method private final i(Ljava/util/function/Consumer;)V
    .locals 9

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lhtz;->f:Z

    .line 3
    .line 4
    iget-object v0, p0, Lhtz;->j:Lacjv;

    .line 5
    .line 6
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 7
    .line 8
    move-object v1, v0

    .line 9
    check-cast v1, Lojv;

    .line 10
    .line 11
    invoke-virtual {v1}, Lojv;->ag()Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    const-string v2, "The keyboard context is null, failed to show gradient animation"

    .line 16
    .line 17
    if-nez v1, :cond_0

    .line 18
    .line 19
    sget-object p0, Lhtz;->l:Lxhg;

    .line 20
    .line 21
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const/16 p1, 0xb3

    .line 28
    .line 29
    const-string v0, "JarvisAccessPointAnimationController.java"

    .line 30
    .line 31
    const-string v1, "com/google/android/apps/inputmethod/libs/jarvis/accesspoint/JarvisAccessPointAnimationController"

    .line 32
    .line 33
    const-string v3, "maybeShowGradientAnimation"

    .line 34
    .line 35
    invoke-interface {p0, v1, v3, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    check-cast p0, Lxhd;

    .line 40
    .line 41
    invoke-interface {p0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    return-void

    .line 45
    :cond_0
    check-cast v0, Lhva;

    .line 46
    .line 47
    invoke-virtual {v0}, Lhva;->e()Lmvd;

    .line 48
    .line 49
    .line 50
    move-result-object v4

    .line 51
    new-instance v3, Lnah;

    .line 52
    .line 53
    invoke-static {v1}, Lfhf;->bz(Landroid/content/Context;)[I

    .line 54
    .line 55
    .line 56
    move-result-object v5

    .line 57
    new-instance v7, Lhrc;

    .line 58
    .line 59
    const/16 v0, 0x14

    .line 60
    .line 61
    invoke-direct {v7, p0, v0}, Lhrc;-><init>(Ljava/lang/Object;I)V

    .line 62
    .line 63
    .line 64
    sget-object v8, Lhtz;->m:Lj$/time/Duration;

    .line 65
    .line 66
    move-object v6, p1

    .line 67
    invoke-direct/range {v3 .. v8}, Lnah;-><init>(Lmvd;[ILjava/util/function/Consumer;Ljava/lang/Runnable;Lj$/time/Duration;)V

    .line 68
    .line 69
    .line 70
    iput-object v3, p0, Lhtz;->g:Lnaf;

    .line 71
    .line 72
    iget-object p0, p0, Lhtz;->b:Lhve;

    .line 73
    .line 74
    invoke-virtual {p0}, Lhve;->d()Z

    .line 75
    .line 76
    .line 77
    move-result p1

    .line 78
    if-nez p1, :cond_4

    .line 79
    .line 80
    iget-object p1, p0, Lhve;->f:Lacjv;

    .line 81
    .line 82
    iget-object p1, p1, Lacjv;->a:Ljava/lang/Object;

    .line 83
    .line 84
    check-cast p1, Lojv;

    .line 85
    .line 86
    invoke-virtual {p1}, Lojv;->ag()Landroid/content/Context;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    if-nez p1, :cond_1

    .line 91
    .line 92
    sget-object p0, Lhve;->a:Lxhg;

    .line 93
    .line 94
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    check-cast p0, Lxhd;

    .line 99
    .line 100
    const/16 p1, 0xb7

    .line 101
    .line 102
    const-string v0, "JarvisAnimationAccessPointProvider.java"

    .line 103
    .line 104
    const-string v1, "com/google/android/apps/inputmethod/libs/jarvis/accesspoint/JarvisAnimationAccessPointProvider"

    .line 105
    .line 106
    const-string v3, "showGradientAnimation"

    .line 107
    .line 108
    invoke-interface {p0, v1, v3, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    check-cast p0, Lxhd;

    .line 113
    .line 114
    invoke-interface {p0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    goto :goto_0

    .line 118
    :cond_1
    invoke-static {p1}, Lrme;->d(Landroid/content/Context;)Z

    .line 119
    .line 120
    .line 121
    move-result p1

    .line 122
    if-eqz p1, :cond_2

    .line 123
    .line 124
    sget-object p1, Lrme;->m:Lomh;

    .line 125
    .line 126
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object p1

    .line 130
    check-cast p1, Ljava/lang/Boolean;

    .line 131
    .line 132
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 133
    .line 134
    .line 135
    move-result p1

    .line 136
    if-eqz p1, :cond_4

    .line 137
    .line 138
    :cond_2
    iget-object p1, v4, Lmvd;->n:Lmvc;

    .line 139
    .line 140
    instance-of p1, p1, Lnaf;

    .line 141
    .line 142
    if-nez p1, :cond_3

    .line 143
    .line 144
    invoke-virtual {v4}, Lmvd;->d()Lmuy;

    .line 145
    .line 146
    .line 147
    move-result-object p1

    .line 148
    iput-object v3, p1, Lmuy;->i:Lmvc;

    .line 149
    .line 150
    iput-object v3, p1, Lmuy;->j:Lmuz;

    .line 151
    .line 152
    sget-object v0, Lmvg;->a:Lmvg;

    .line 153
    .line 154
    const v1, 0x7f0e06e6

    .line 155
    .line 156
    .line 157
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 158
    .line 159
    .line 160
    move-result-object v1

    .line 161
    invoke-static {v0, v1}, Lwze;->k(Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 162
    .line 163
    .line 164
    move-result-object v0

    .line 165
    const-string v1, "holder_specific_layout"

    .line 166
    .line 167
    invoke-virtual {p1, v1, v0}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 168
    .line 169
    .line 170
    invoke-virtual {p1}, Lmuy;->a()Lmvd;

    .line 171
    .line 172
    .line 173
    move-result-object v4

    .line 174
    :cond_3
    invoke-virtual {p0, v4}, Lhve;->b(Lmvd;)V

    .line 175
    .line 176
    .line 177
    :cond_4
    :goto_0
    return-void
.end method


# virtual methods
.method public final c()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhtz;->f()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lhtz;->j:Lacjv;

    .line 5
    .line 6
    invoke-virtual {p0}, Lacjv;->ac()V

    .line 7
    .line 8
    .line 9
    invoke-virtual {p0}, Lacjv;->ab()V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final d(Landroid/view/View;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lhtz;->j:Lacjv;

    .line 2
    .line 3
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v0, Lojv;

    .line 6
    .line 7
    invoke-virtual {v0}, Lojv;->ah()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const-string v1, "maybeRequestSuperIcon"

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/libs/jarvis/accesspoint/JarvisAccessPointAnimationController"

    .line 14
    .line 15
    const-string v3, "JarvisAccessPointAnimationController.java"

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    sget-object p0, Lhtz;->l:Lxhg;

    .line 20
    .line 21
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const/16 p1, 0xd4

    .line 28
    .line 29
    invoke-interface {p0, v2, v1, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Lxhd;

    .line 34
    .line 35
    const-string p1, "Module is destroyed, skipping maybeRequestSuperIcon"

    .line 36
    .line 37
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    iget-object v0, p0, Lhtz;->h:Lrmo;

    .line 42
    .line 43
    if-nez v0, :cond_1

    .line 44
    .line 45
    sget-object v0, Lhtz;->l:Lxhg;

    .line 46
    .line 47
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    check-cast v0, Lxhd;

    .line 52
    .line 53
    const/16 v4, 0xd8

    .line 54
    .line 55
    invoke-interface {v0, v2, v1, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    check-cast v0, Lxhd;

    .line 60
    .line 61
    const-string v1, "created RemoteAccessPointHelper"

    .line 62
    .line 63
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    new-instance v0, Lhty;

    .line 67
    .line 68
    invoke-direct {v0, p0}, Lhty;-><init>(Lhtz;)V

    .line 69
    .line 70
    .line 71
    iget-object v1, p0, Lhtz;->c:Lqhw;

    .line 72
    .line 73
    sget-object v2, Lmvg;->a:Lmvg;

    .line 74
    .line 75
    invoke-static {v0, v1, v2}, Lhvg;->a(Lrmn;Lqhw;Lmvg;)Lrmo;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    iput-object v0, p0, Lhtz;->h:Lrmo;

    .line 80
    .line 81
    :cond_1
    sget-object p0, Lmvg;->a:Lmvg;

    .line 82
    .line 83
    invoke-virtual {v0, p0, p1}, Lrmo;->c(Lmvg;Landroid/view/View;)V

    .line 84
    .line 85
    .line 86
    :goto_0
    return-void
.end method

.method public final e(Z)V
    .locals 12

    .line 1
    iget-object v0, p0, Lhtz;->b:Lhve;

    .line 2
    .line 3
    invoke-virtual {v0}, Lhve;->d()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_b

    .line 8
    .line 9
    sget-object v1, Lhwk;->an:Lomh;

    .line 10
    .line 11
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    check-cast v1, Ljava/lang/Boolean;

    .line 16
    .line 17
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    const/4 v2, 0x0

    .line 22
    const/4 v3, 0x1

    .line 23
    if-eqz v1, :cond_1

    .line 24
    .line 25
    iget-object p0, p0, Lhtz;->i:Lhue;

    .line 26
    .line 27
    iget-object p1, p0, Lhue;->b:Landroid/view/View;

    .line 28
    .line 29
    if-eqz p1, :cond_b

    .line 30
    .line 31
    const v0, 0x7f0b0084

    .line 32
    .line 33
    .line 34
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    iget-object v0, p0, Lhue;->a:Lhub;

    .line 39
    .line 40
    if-eqz v0, :cond_0

    .line 41
    .line 42
    invoke-virtual {v0}, Lhub;->c()Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    if-eqz v0, :cond_0

    .line 47
    .line 48
    iget-object v0, p0, Lhue;->a:Lhub;

    .line 49
    .line 50
    iget-object v1, v0, Lhub;->a:Landroid/view/View;

    .line 51
    .line 52
    if-eq v1, p1, :cond_b

    .line 53
    .line 54
    invoke-virtual {v0}, Lhub;->b()V

    .line 55
    .line 56
    .line 57
    const/4 p1, 0x0

    .line 58
    iput-object p1, p0, Lhue;->a:Lhub;

    .line 59
    .line 60
    return-void

    .line 61
    :cond_0
    if-eqz p1, :cond_b

    .line 62
    .line 63
    invoke-virtual {p1}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    const v1, 0x7f070057

    .line 68
    .line 69
    .line 70
    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    int-to-float v0, v0

    .line 75
    new-instance v1, Lhub;

    .line 76
    .line 77
    new-instance v4, Lhug;

    .line 78
    .line 79
    invoke-direct {v4, p0, v3}, Lhug;-><init>(Ljava/lang/Object;I)V

    .line 80
    .line 81
    .line 82
    invoke-direct {v1, v0, p1, v4, v2}, Lhub;-><init>(FLandroid/view/View;Ljava/lang/Runnable;Z)V

    .line 83
    .line 84
    .line 85
    iput-object v1, p0, Lhue;->a:Lhub;

    .line 86
    .line 87
    iget-object p0, p0, Lhue;->a:Lhub;

    .line 88
    .line 89
    invoke-virtual {p0}, Lhub;->d()V

    .line 90
    .line 91
    .line 92
    return-void

    .line 93
    :cond_1
    sget-object v1, Lhwk;->ad:Lomh;

    .line 94
    .line 95
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v4

    .line 99
    check-cast v4, Ljava/lang/Boolean;

    .line 100
    .line 101
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 102
    .line 103
    .line 104
    move-result v4

    .line 105
    if-eqz v4, :cond_a

    .line 106
    .line 107
    if-nez p1, :cond_7

    .line 108
    .line 109
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object v1

    .line 113
    check-cast v1, Ljava/lang/Boolean;

    .line 114
    .line 115
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 116
    .line 117
    .line 118
    move-result v1

    .line 119
    const-string v4, "jarvis_expand_label_animation_current_session"

    .line 120
    .line 121
    if-nez v1, :cond_2

    .line 122
    .line 123
    iget-object p1, v0, Lhve;->d:Lqzm;

    .line 124
    .line 125
    invoke-virtual {p1, v4}, Lqzm;->w(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    goto/16 :goto_0

    .line 129
    .line 130
    :cond_2
    iget-object v1, v0, Lhve;->d:Lqzm;

    .line 131
    .line 132
    invoke-virtual {v1, v4, v2}, Lcgm;->b(Ljava/lang/String;I)I

    .line 133
    .line 134
    .line 135
    move-result v4

    .line 136
    if-nez v4, :cond_3

    .line 137
    .line 138
    invoke-virtual {v0, v2}, Lhve;->c(I)V

    .line 139
    .line 140
    .line 141
    goto/16 :goto_1

    .line 142
    .line 143
    :cond_3
    const/4 v5, 0x3

    .line 144
    if-gt v4, v5, :cond_6

    .line 145
    .line 146
    const-string v6, "jarvis_expand_label_animation_shown_times_in_session"

    .line 147
    .line 148
    invoke-virtual {v1, v6, v2}, Lcgm;->b(Ljava/lang/String;I)I

    .line 149
    .line 150
    .line 151
    move-result v6

    .line 152
    const-string v7, "jarvis_jarvis_writing_tools_last_used_timestamp"

    .line 153
    .line 154
    const-wide/16 v8, 0x0

    .line 155
    .line 156
    invoke-virtual {v1, v7, v8, v9}, Lcgm;->c(Ljava/lang/String;J)J

    .line 157
    .line 158
    .line 159
    move-result-wide v10

    .line 160
    invoke-static {v10, v11}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 161
    .line 162
    .line 163
    move-result-object v7

    .line 164
    if-nez v6, :cond_4

    .line 165
    .line 166
    if-eq v4, v3, :cond_7

    .line 167
    .line 168
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 169
    .line 170
    .line 171
    move-result-object v1

    .line 172
    sget-object v4, Lhve;->c:Lj$/time/Duration;

    .line 173
    .line 174
    invoke-virtual {v1, v4}, Lj$/time/Instant;->minus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 175
    .line 176
    .line 177
    move-result-object v1

    .line 178
    invoke-virtual {v1, v7}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 179
    .line 180
    .line 181
    move-result v1

    .line 182
    if-eqz v1, :cond_6

    .line 183
    .line 184
    goto :goto_1

    .line 185
    :cond_4
    const-string v10, "jarvis_expand_label_animation_shown_timestamp_in_session"

    .line 186
    .line 187
    invoke-virtual {v1, v10, v8, v9}, Lcgm;->c(Ljava/lang/String;J)J

    .line 188
    .line 189
    .line 190
    move-result-wide v8

    .line 191
    invoke-static {v8, v9}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 192
    .line 193
    .line 194
    move-result-object v1

    .line 195
    invoke-virtual {v7, v1}, Lj$/time/Instant;->isBefore(Lj$/time/Instant;)Z

    .line 196
    .line 197
    .line 198
    move-result v8

    .line 199
    if-eqz v8, :cond_5

    .line 200
    .line 201
    if-ge v6, v5, :cond_6

    .line 202
    .line 203
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 204
    .line 205
    .line 206
    move-result-object v4

    .line 207
    sget-object v5, Lhve;->b:Lj$/time/Duration;

    .line 208
    .line 209
    invoke-virtual {v4, v5}, Lj$/time/Instant;->minus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 210
    .line 211
    .line 212
    move-result-object v4

    .line 213
    invoke-virtual {v4, v1}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 214
    .line 215
    .line 216
    move-result v1

    .line 217
    if-eqz v1, :cond_6

    .line 218
    .line 219
    goto :goto_1

    .line 220
    :cond_5
    invoke-virtual {v0, v4}, Lhve;->c(I)V

    .line 221
    .line 222
    .line 223
    add-int/2addr v4, v3

    .line 224
    if-gt v4, v5, :cond_6

    .line 225
    .line 226
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 227
    .line 228
    .line 229
    move-result-object v1

    .line 230
    sget-object v4, Lhve;->c:Lj$/time/Duration;

    .line 231
    .line 232
    invoke-virtual {v1, v4}, Lj$/time/Instant;->minus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 233
    .line 234
    .line 235
    move-result-object v1

    .line 236
    invoke-virtual {v1, v7}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 237
    .line 238
    .line 239
    move-result v1

    .line 240
    if-nez v1, :cond_7

    .line 241
    .line 242
    :cond_6
    :goto_0
    new-instance p1, Lhiz;

    .line 243
    .line 244
    const/16 v0, 0x9

    .line 245
    .line 246
    invoke-direct {p1, p0, v0}, Lhiz;-><init>(Ljava/lang/Object;I)V

    .line 247
    .line 248
    .line 249
    invoke-direct {p0, p1}, Lhtz;->i(Ljava/util/function/Consumer;)V

    .line 250
    .line 251
    .line 252
    goto :goto_2

    .line 253
    :cond_7
    :goto_1
    new-instance v1, Lefj;

    .line 254
    .line 255
    const/4 v4, 0x6

    .line 256
    invoke-direct {v1, p0, p1, v4}, Lefj;-><init>(Ljava/lang/Object;ZI)V

    .line 257
    .line 258
    .line 259
    invoke-virtual {v0}, Lhve;->d()Z

    .line 260
    .line 261
    .line 262
    move-result p1

    .line 263
    if-nez p1, :cond_9

    .line 264
    .line 265
    iget-object p1, v0, Lhve;->f:Lacjv;

    .line 266
    .line 267
    iget-object p1, p1, Lacjv;->a:Ljava/lang/Object;

    .line 268
    .line 269
    check-cast p1, Lhva;

    .line 270
    .line 271
    invoke-virtual {p1}, Lhva;->e()Lmvd;

    .line 272
    .line 273
    .line 274
    move-result-object p1

    .line 275
    new-instance v4, Lhmm;

    .line 276
    .line 277
    const/16 v5, 0x14

    .line 278
    .line 279
    invoke-direct {v4, v0, v1, v5}, Lhmm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 280
    .line 281
    .line 282
    new-instance v1, Lhug;

    .line 283
    .line 284
    const/4 v5, 0x7

    .line 285
    invoke-direct {v1, v0, v5}, Lhug;-><init>(Ljava/lang/Object;I)V

    .line 286
    .line 287
    .line 288
    iget-object v5, p1, Lmvd;->n:Lmvc;

    .line 289
    .line 290
    instance-of v5, v5, Lnaf;

    .line 291
    .line 292
    const-wide/16 v6, 0x3

    .line 293
    .line 294
    invoke-static {v6, v7}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 295
    .line 296
    .line 297
    move-result-object v6

    .line 298
    if-nez v5, :cond_8

    .line 299
    .line 300
    new-instance v5, Lnag;

    .line 301
    .line 302
    invoke-direct {v5, p1, v4, v1, v6}, Lnag;-><init>(Lmvd;Ljava/lang/Runnable;Ljava/lang/Runnable;Lj$/time/Duration;)V

    .line 303
    .line 304
    .line 305
    invoke-virtual {p1}, Lmvd;->d()Lmuy;

    .line 306
    .line 307
    .line 308
    move-result-object p1

    .line 309
    iput-object v5, p1, Lmuy;->i:Lmvc;

    .line 310
    .line 311
    iput-object v5, p1, Lmuy;->j:Lmuz;

    .line 312
    .line 313
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 314
    .line 315
    const-string v4, "expand_label_on_top_bar"

    .line 316
    .line 317
    invoke-virtual {p1, v4, v1}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 318
    .line 319
    .line 320
    invoke-virtual {p1}, Lmuy;->a()Lmvd;

    .line 321
    .line 322
    .line 323
    move-result-object p1

    .line 324
    :cond_8
    invoke-virtual {v0, p1}, Lhve;->b(Lmvd;)V

    .line 325
    .line 326
    .line 327
    :cond_9
    iput-boolean v3, p0, Lhtz;->f:Z

    .line 328
    .line 329
    goto :goto_2

    .line 330
    :cond_a
    new-instance v0, Lhtx;

    .line 331
    .line 332
    invoke-direct {v0, p0, p1}, Lhtx;-><init>(Lhtz;Z)V

    .line 333
    .line 334
    .line 335
    invoke-direct {p0, v0}, Lhtz;->i(Ljava/util/function/Consumer;)V

    .line 336
    .line 337
    .line 338
    :goto_2
    iget-object p1, p0, Lhtz;->c:Lqhw;

    .line 339
    .line 340
    sget-object v0, Lhxj;->d:Lhxj;

    .line 341
    .line 342
    iget-boolean p0, p0, Lhtz;->f:Z

    .line 343
    .line 344
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 345
    .line 346
    .line 347
    move-result-object p0

    .line 348
    new-array v1, v3, [Ljava/lang/Object;

    .line 349
    .line 350
    aput-object p0, v1, v2

    .line 351
    .line 352
    invoke-interface {p1, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 353
    .line 354
    .line 355
    :cond_b
    return-void
.end method

.method public final f()V
    .locals 0

    .line 1
    iget-object p0, p0, Lhtz;->g:Lnaf;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lnaf;->f()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final g()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lhtz;->h:Lrmo;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-boolean p0, p0, Lrmo;->f:Z

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x1

    .line 12
    :goto_0
    return p0
.end method

.method public final h(ILrco;)V
    .locals 0

    .line 1
    add-int/lit8 p1, p1, -0x1

    .line 2
    .line 3
    if-eqz p1, :cond_1

    .line 4
    .line 5
    iget-object p1, p0, Lhtz;->b:Lhve;

    .line 6
    .line 7
    invoke-virtual {p1}, Lhve;->d()Z

    .line 8
    .line 9
    .line 10
    move-result p2

    .line 11
    if-eqz p2, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Lhtz;->g()Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    invoke-virtual {p1, p0}, Lhve;->a(Z)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-object p1, p0, Lhtz;->h:Lrmo;

    .line 22
    .line 23
    if-eqz p1, :cond_3

    .line 24
    .line 25
    iget-boolean p1, p1, Lrmo;->q:Z

    .line 26
    .line 27
    if-eqz p1, :cond_3

    .line 28
    .line 29
    invoke-virtual {p0}, Lhtz;->c()V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    iput-object p2, p0, Lhtz;->d:Lrco;

    .line 34
    .line 35
    iget-object p1, p0, Lhtz;->b:Lhve;

    .line 36
    .line 37
    invoke-virtual {p1}, Lhve;->d()Z

    .line 38
    .line 39
    .line 40
    move-result p1

    .line 41
    if-nez p1, :cond_3

    .line 42
    .line 43
    iget-object p1, p0, Lhtz;->h:Lrmo;

    .line 44
    .line 45
    if-eqz p1, :cond_2

    .line 46
    .line 47
    iget-boolean p1, p1, Lrmo;->q:Z

    .line 48
    .line 49
    if-nez p1, :cond_3

    .line 50
    .line 51
    :cond_2
    const/4 p1, 0x0

    .line 52
    invoke-virtual {p0, p1}, Lhtz;->e(Z)V

    .line 53
    .line 54
    .line 55
    :cond_3
    :goto_0
    return-void
.end method
