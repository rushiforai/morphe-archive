.class final Ladqk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laaxj;


# static fields
.field static final a:Laaxj;

.field static final b:Laaxj;

.field static final c:Laaxj;

.field static final d:Laaxj;

.field static final e:Laaxj;

.field static final f:Laaxj;

.field static final g:Laaxj;

.field static final h:Laaxj;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Ladqk;

    .line 2
    .line 3
    const/4 v1, 0x7

    .line 4
    invoke-direct {v0, v1}, Ladqk;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Ladqk;->h:Laaxj;

    .line 8
    .line 9
    new-instance v0, Ladqk;

    .line 10
    .line 11
    const/4 v1, 0x6

    .line 12
    invoke-direct {v0, v1}, Ladqk;-><init>(I)V

    .line 13
    .line 14
    .line 15
    sput-object v0, Ladqk;->g:Laaxj;

    .line 16
    .line 17
    new-instance v0, Ladqk;

    .line 18
    .line 19
    const/4 v1, 0x5

    .line 20
    invoke-direct {v0, v1}, Ladqk;-><init>(I)V

    .line 21
    .line 22
    .line 23
    sput-object v0, Ladqk;->f:Laaxj;

    .line 24
    .line 25
    new-instance v0, Ladqk;

    .line 26
    .line 27
    const/4 v1, 0x4

    .line 28
    invoke-direct {v0, v1}, Ladqk;-><init>(I)V

    .line 29
    .line 30
    .line 31
    sput-object v0, Ladqk;->e:Laaxj;

    .line 32
    .line 33
    new-instance v0, Ladqk;

    .line 34
    .line 35
    const/4 v1, 0x3

    .line 36
    invoke-direct {v0, v1}, Ladqk;-><init>(I)V

    .line 37
    .line 38
    .line 39
    sput-object v0, Ladqk;->d:Laaxj;

    .line 40
    .line 41
    new-instance v0, Ladqk;

    .line 42
    .line 43
    const/4 v1, 0x2

    .line 44
    invoke-direct {v0, v1}, Ladqk;-><init>(I)V

    .line 45
    .line 46
    .line 47
    sput-object v0, Ladqk;->c:Laaxj;

    .line 48
    .line 49
    new-instance v0, Ladqk;

    .line 50
    .line 51
    const/4 v1, 0x1

    .line 52
    invoke-direct {v0, v1}, Ladqk;-><init>(I)V

    .line 53
    .line 54
    .line 55
    sput-object v0, Ladqk;->b:Laaxj;

    .line 56
    .line 57
    new-instance v0, Ladqk;

    .line 58
    .line 59
    const/4 v1, 0x0

    .line 60
    invoke-direct {v0, v1}, Ladqk;-><init>(I)V

    .line 61
    .line 62
    .line 63
    sput-object v0, Ladqk;->a:Laaxj;

    .line 64
    .line 65
    return-void
.end method

.method private constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Ladqk;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(I)Z
    .locals 3

    .line 1
    iget p0, p0, Ladqk;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x0

    .line 5
    const/4 v2, 0x1

    .line 6
    packed-switch p0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    invoke-static {p1}, La;->aO(I)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    goto :goto_3

    .line 14
    :pswitch_0
    if-eqz p1, :cond_1

    .line 15
    .line 16
    if-eq p1, v2, :cond_0

    .line 17
    .line 18
    const/4 p0, 0x2

    .line 19
    if-ne p1, p0, :cond_2

    .line 20
    .line 21
    sget-object v0, Ladqz;->c:Ladqz;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    sget-object v0, Ladqz;->b:Ladqz;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    sget-object v0, Ladqz;->a:Ladqz;

    .line 28
    .line 29
    :cond_2
    :goto_0
    if-eqz v0, :cond_3

    .line 30
    .line 31
    goto :goto_2

    .line 32
    :pswitch_1
    invoke-static {p1}, La;->aP(I)Z

    .line 33
    .line 34
    .line 35
    move-result v1

    .line 36
    goto :goto_3

    .line 37
    :pswitch_2
    packed-switch p1, :pswitch_data_1

    .line 38
    .line 39
    .line 40
    goto :goto_1

    .line 41
    :pswitch_3
    sget-object v0, Ladqn;->g:Ladqn;

    .line 42
    .line 43
    goto :goto_1

    .line 44
    :pswitch_4
    sget-object v0, Ladqn;->f:Ladqn;

    .line 45
    .line 46
    goto :goto_1

    .line 47
    :pswitch_5
    sget-object v0, Ladqn;->e:Ladqn;

    .line 48
    .line 49
    goto :goto_1

    .line 50
    :pswitch_6
    sget-object v0, Ladqn;->d:Ladqn;

    .line 51
    .line 52
    goto :goto_1

    .line 53
    :pswitch_7
    sget-object v0, Ladqn;->c:Ladqn;

    .line 54
    .line 55
    goto :goto_1

    .line 56
    :pswitch_8
    sget-object v0, Ladqn;->b:Ladqn;

    .line 57
    .line 58
    goto :goto_1

    .line 59
    :pswitch_9
    sget-object v0, Ladqn;->a:Ladqn;

    .line 60
    .line 61
    :goto_1
    if-eqz v0, :cond_3

    .line 62
    .line 63
    goto :goto_2

    .line 64
    :pswitch_a
    invoke-static {p1}, La;->aF(I)I

    .line 65
    .line 66
    .line 67
    move-result p0

    .line 68
    if-eqz p0, :cond_3

    .line 69
    .line 70
    :goto_2
    move v1, v2

    .line 71
    goto :goto_3

    .line 72
    :pswitch_b
    invoke-static {p1}, La;->aQ(I)Z

    .line 73
    .line 74
    .line 75
    move-result v1

    .line 76
    :cond_3
    :goto_3
    return v1

    .line 77
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_b
        :pswitch_a
        :pswitch_2
        :pswitch_1
        :pswitch_b
        :pswitch_0
        :pswitch_1
    .end packed-switch

    .line 78
    .line 79
    .line 80
    .line 81
    .line 82
    .line 83
    .line 84
    .line 85
    .line 86
    :pswitch_data_1
    .packed-switch 0x0
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
    .end packed-switch
.end method
