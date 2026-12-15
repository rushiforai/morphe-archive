.class public final Lrsw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrtc;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lrsw;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method private static b(Ljava/lang/String;Lrwt;)Lrwv;
    .locals 4

    .line 1
    iget-object p1, p1, Lrwt;->f:Lrwr;

    .line 2
    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    sget-object p1, Lrwr;->c:Lrwr;

    .line 6
    .line 7
    :cond_0
    iget-wide v0, p1, Lrwr;->j:D

    .line 8
    .line 9
    const-wide v2, 0x406fe00000000000L    # 255.0

    .line 10
    .line 11
    .line 12
    .line 13
    .line 14
    mul-double/2addr v0, v2

    .line 15
    invoke-static {v0, v1}, Ljava/lang/Math;->round(D)J

    .line 16
    .line 17
    .line 18
    move-result-wide v0

    .line 19
    long-to-int p1, v0

    .line 20
    const/16 v0, 0xff

    .line 21
    .line 22
    invoke-static {v0, p1}, Ljava/lang/Math;->min(II)I

    .line 23
    .line 24
    .line 25
    move-result p1

    .line 26
    const/4 v0, 0x0

    .line 27
    invoke-static {v0, p1}, Ljava/lang/Math;->max(II)I

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    invoke-static {p1, v0, v0, v0}, Landroid/graphics/Color;->argb(IIII)I

    .line 32
    .line 33
    .line 34
    move-result p1

    .line 35
    invoke-static {p1}, Lrvl;->b(I)Lrwr;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    invoke-static {p0, p1}, Lrvl;->m(Ljava/lang/String;Lrwr;)Lrwv;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    return-object p0
.end method


# virtual methods
.method public final a(Lrwu;Ljava/util/Set;)Lrwu;
    .locals 2

    .line 1
    iget p0, p0, Lrsw;->$cid:I

    .line 2
    .line 3
    if-nez p0, :cond_4

    .line 4
    .line 5
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    iget-object p1, p1, Lrwu;->b:Laaxu;

    .line 10
    .line 11
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 16
    .line 17
    .line 18
    move-result p2

    .line 19
    if-eqz p2, :cond_3

    .line 20
    .line 21
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p2

    .line 25
    check-cast p2, Lrwt;

    .line 26
    .line 27
    iget v0, p2, Lrwt;->e:I

    .line 28
    .line 29
    invoke-static {v0}, Lrws;->b(I)Lrws;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    if-nez v0, :cond_0

    .line 34
    .line 35
    sget-object v0, Lrws;->a:Lrws;

    .line 36
    .line 37
    :cond_0
    sget-object v1, Lrws;->d:Lrws;

    .line 38
    .line 39
    if-ne v0, v1, :cond_2

    .line 40
    .line 41
    iget-object v0, p2, Lrwt;->d:Laaxu;

    .line 42
    .line 43
    const-string v1, ".keyboard-body-area"

    .line 44
    .line 45
    invoke-interface {v0, v1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-eqz v0, :cond_1

    .line 50
    .line 51
    const-string v0, "black_overlay_body_color"

    .line 52
    .line 53
    invoke-static {v0, p2}, Lrsw;->b(Ljava/lang/String;Lrwt;)Lrwv;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    invoke-virtual {p0, v0}, Laawz;->aH(Lrwv;)V

    .line 58
    .line 59
    .line 60
    :cond_1
    iget-object v0, p2, Lrwt;->d:Laaxu;

    .line 61
    .line 62
    const-string v1, ".keyboard-header-area"

    .line 63
    .line 64
    invoke-interface {v0, v1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    if-eqz v0, :cond_2

    .line 69
    .line 70
    const-string v0, "black_overlay_header_color"

    .line 71
    .line 72
    invoke-static {v0, p2}, Lrsw;->b(Ljava/lang/String;Lrwt;)Lrwv;

    .line 73
    .line 74
    .line 75
    move-result-object p2

    .line 76
    invoke-virtual {p0, p2}, Laawz;->aH(Lrwv;)V

    .line 77
    .line 78
    .line 79
    :cond_2
    goto :goto_0

    .line 80
    :cond_3
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    move-object p1, p0

    .line 85
    check-cast p1, Lrwu;

    .line 86
    .line 87
    :cond_4
    return-object p1
.end method
