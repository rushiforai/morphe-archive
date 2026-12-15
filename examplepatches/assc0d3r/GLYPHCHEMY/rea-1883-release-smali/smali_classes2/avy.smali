.class public final synthetic Lavy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbmr;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lavy;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lavy;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lavy;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lavy;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lavy;->b:Ljava/lang/Object;

    iput-object p2, p0, Lavy;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 2

    .line 1
    iget v0, p0, Lavy;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_3

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_2

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_0

    .line 13
    .line 14
    check-cast p1, Landroid/content/res/Configuration;

    .line 15
    .line 16
    iget-object p1, p0, Lavy;->b:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast p1, Lcus;

    .line 19
    .line 20
    iget-object v0, p1, Lcus;->e:Lcuq;

    .line 21
    .line 22
    if-eqz v0, :cond_5

    .line 23
    .line 24
    iget-object p0, p0, Lavy;->a:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast p0, Landroid/app/Activity;

    .line 27
    .line 28
    invoke-virtual {p1, p0}, Lcus;->a(Landroid/app/Activity;)Lcty;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    invoke-virtual {v0, p0, p1}, Lcuq;->a(Landroid/app/Activity;Lcty;)V

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    check-cast p1, Lann;

    .line 37
    .line 38
    const-string p1, "SurfaceViewImpl"

    .line 39
    .line 40
    invoke-static {p1, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 41
    .line 42
    .line 43
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 44
    .line 45
    const/16 v0, 0x1d

    .line 46
    .line 47
    if-lt p1, v0, :cond_1

    .line 48
    .line 49
    iget-object p1, p0, Lavy;->a:Ljava/lang/Object;

    .line 50
    .line 51
    if-eqz p1, :cond_1

    .line 52
    .line 53
    check-cast p1, Layl;

    .line 54
    .line 55
    invoke-virtual {p1}, Layl;->a()V

    .line 56
    .line 57
    .line 58
    :cond_1
    iget-object p0, p0, Lavy;->b:Ljava/lang/Object;

    .line 59
    .line 60
    if-eqz p0, :cond_5

    .line 61
    .line 62
    check-cast p0, Lvqp;

    .line 63
    .line 64
    invoke-virtual {p0}, Lvqp;->d()V

    .line 65
    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_2
    check-cast p1, Lanj;

    .line 69
    .line 70
    iget-object p1, p0, Lavy;->a:Ljava/lang/Object;

    .line 71
    .line 72
    move-object v0, p1

    .line 73
    check-cast v0, Lawq;

    .line 74
    .line 75
    invoke-virtual {v0}, Lawq;->close()V

    .line 76
    .line 77
    .line 78
    iget-object p0, p0, Lavy;->b:Ljava/lang/Object;

    .line 79
    .line 80
    check-cast p0, Lawz;

    .line 81
    .line 82
    iget-object v0, p0, Lawz;->h:Ljava/util/Map;

    .line 83
    .line 84
    invoke-interface {v0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    check-cast p1, Landroid/view/Surface;

    .line 89
    .line 90
    if-eqz p1, :cond_5

    .line 91
    .line 92
    iget-object p0, p0, Lawz;->b:Lawu;

    .line 93
    .line 94
    invoke-virtual {p0, p1}, Lawi;->g(Landroid/view/Surface;)V

    .line 95
    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_3
    check-cast p1, Lann;

    .line 99
    .line 100
    iget-object p1, p0, Lavy;->b:Ljava/lang/Object;

    .line 101
    .line 102
    check-cast p1, Landroid/view/Surface;

    .line 103
    .line 104
    invoke-virtual {p1}, Landroid/view/Surface;->release()V

    .line 105
    .line 106
    .line 107
    iget-object p0, p0, Lavy;->a:Ljava/lang/Object;

    .line 108
    .line 109
    check-cast p0, Landroid/graphics/SurfaceTexture;

    .line 110
    .line 111
    invoke-virtual {p0}, Landroid/graphics/SurfaceTexture;->release()V

    .line 112
    .line 113
    .line 114
    goto :goto_0

    .line 115
    :cond_4
    check-cast p1, Lanj;

    .line 116
    .line 117
    iget-object p1, p0, Lavy;->b:Ljava/lang/Object;

    .line 118
    .line 119
    move-object v0, p1

    .line 120
    check-cast v0, Lawq;

    .line 121
    .line 122
    invoke-virtual {v0}, Lawq;->close()V

    .line 123
    .line 124
    .line 125
    iget-object p0, p0, Lavy;->a:Ljava/lang/Object;

    .line 126
    .line 127
    check-cast p0, Lawg;

    .line 128
    .line 129
    iget-object v0, p0, Lawg;->g:Ljava/util/Map;

    .line 130
    .line 131
    invoke-interface {v0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object p1

    .line 135
    check-cast p1, Landroid/view/Surface;

    .line 136
    .line 137
    if-eqz p1, :cond_5

    .line 138
    .line 139
    iget-object p0, p0, Lawg;->b:Lawi;

    .line 140
    .line 141
    invoke-virtual {p0, p1}, Lawi;->g(Landroid/view/Surface;)V

    .line 142
    .line 143
    .line 144
    :cond_5
    :goto_0
    return-void
.end method
