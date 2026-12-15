.class public final Ltcn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltcw;


# instance fields
.field private final a:Ltct;


# direct methods
.method public constructor <init>(Ltct;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltcn;->a:Ltct;

    .line 5
    .line 6
    return-void
.end method

.method private static c(Ltbx;)Z
    .locals 1

    .line 1
    const-string v0, "com.google.android.gm"

    .line 2
    .line 3
    iget-object p0, p0, Ltbx;->a:Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method private static d(Ltbx;)Z
    .locals 1

    .line 1
    iget-object p0, p0, Ltbx;->b:Ltbw;

    .line 2
    .line 3
    iget p0, p0, Ltbw;->f:I

    .line 4
    .line 5
    sget v0, Ltbv;->c:I

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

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


# virtual methods
.method public final a(Ltbx;Ltau;)Z
    .locals 3

    .line 1
    invoke-virtual {p2}, Ltau;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    const/4 v2, 0x0

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Ltcn;->a:Ltct;

    .line 11
    .line 12
    invoke-virtual {p0, p1, p2}, Ltct;->a(Ltbx;Ltau;)Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    goto :goto_1

    .line 17
    :pswitch_0
    invoke-static {p1}, Ltcn;->c(Ltbx;)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-eqz p0, :cond_0

    .line 22
    .line 23
    iget-object p0, p1, Ltbx;->b:Ltbw;

    .line 24
    .line 25
    iget p0, p0, Ltbw;->f:I

    .line 26
    .line 27
    sget p1, Ltbv;->d:I

    .line 28
    .line 29
    if-eq p0, p1, :cond_1

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :pswitch_1
    invoke-static {p1}, Ltcn;->c(Ltbx;)Z

    .line 33
    .line 34
    .line 35
    move-result p0

    .line 36
    if-eqz p0, :cond_0

    .line 37
    .line 38
    invoke-static {p1}, Ltcn;->d(Ltbx;)Z

    .line 39
    .line 40
    .line 41
    move-result p0

    .line 42
    if-eqz p0, :cond_0

    .line 43
    .line 44
    goto :goto_1

    .line 45
    :pswitch_2
    invoke-static {p1}, Ltcn;->c(Ltbx;)Z

    .line 46
    .line 47
    .line 48
    move-result p0

    .line 49
    if-eqz p0, :cond_0

    .line 50
    .line 51
    iget-object p0, p1, Ltbx;->b:Ltbw;

    .line 52
    .line 53
    iget p0, p0, Ltbw;->f:I

    .line 54
    .line 55
    sget p1, Ltbv;->b:I

    .line 56
    .line 57
    if-eq p0, p1, :cond_1

    .line 58
    .line 59
    :cond_0
    :goto_0
    :pswitch_3
    move v1, v2

    .line 60
    :cond_1
    :goto_1
    return v1

    .line 61
    :pswitch_data_0
    .packed-switch 0x6
        :pswitch_2
        :pswitch_1
        :pswitch_0
        :pswitch_3
        :pswitch_3
        :pswitch_3
    .end packed-switch
.end method

.method public final b(Ltbx;Lkxr;)I
    .locals 3

    .line 1
    invoke-virtual {p2}, Lkxr;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x2

    .line 6
    const/4 v2, 0x1

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    :pswitch_0
    iget-object p0, p0, Ltcn;->a:Ltct;

    .line 11
    .line 12
    invoke-virtual {p0, p1, p2}, Ltct;->b(Ltbx;Lkxr;)I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    goto :goto_0

    .line 17
    :pswitch_1
    invoke-static {p1}, Ltcn;->c(Ltbx;)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-eqz p0, :cond_0

    .line 22
    .line 23
    iget-object p0, p1, Ltbx;->b:Ltbw;

    .line 24
    .line 25
    iget p1, p0, Ltbw;->f:I

    .line 26
    .line 27
    sget p2, Ltbv;->d:I

    .line 28
    .line 29
    if-ne p1, p2, :cond_0

    .line 30
    .line 31
    iget-boolean p0, p0, Ltbw;->a:Z

    .line 32
    .line 33
    if-eqz p0, :cond_0

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :pswitch_2
    invoke-static {p1}, Ltcn;->c(Ltbx;)Z

    .line 37
    .line 38
    .line 39
    move-result p0

    .line 40
    if-eqz p0, :cond_0

    .line 41
    .line 42
    invoke-static {p1}, Ltcn;->d(Ltbx;)Z

    .line 43
    .line 44
    .line 45
    move-result p0

    .line 46
    if-nez p0, :cond_0

    .line 47
    .line 48
    iget-object p0, p1, Ltbx;->c:Ltaq;

    .line 49
    .line 50
    iget-object p0, p0, Ltaq;->d:Ltao;

    .line 51
    .line 52
    iget-boolean p0, p0, Ltao;->b:Z

    .line 53
    .line 54
    if-nez p0, :cond_0

    .line 55
    .line 56
    iget-object p0, p1, Ltbx;->b:Ltbw;

    .line 57
    .line 58
    iget-boolean p0, p0, Ltbw;->a:Z

    .line 59
    .line 60
    if-nez p0, :cond_1

    .line 61
    .line 62
    :cond_0
    :pswitch_3
    move v1, v2

    .line 63
    :cond_1
    :goto_0
    return v1

    .line 64
    nop

    .line 65
    :pswitch_data_0
    .packed-switch 0x8
        :pswitch_3
        :pswitch_0
        :pswitch_3
        :pswitch_3
        :pswitch_0
        :pswitch_0
        :pswitch_2
        :pswitch_1
        :pswitch_1
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
    .end packed-switch
.end method
