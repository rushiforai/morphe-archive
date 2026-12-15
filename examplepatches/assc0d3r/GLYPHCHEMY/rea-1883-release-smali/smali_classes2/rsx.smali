.class public final synthetic Lrsx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/IntConsumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lrsx;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lrsx;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(I)V
    .locals 2

    .line 1
    iget v0, p0, Lrsx;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_2

    .line 5
    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    iget-object p0, p0, Lrsx;->a:Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v1, 0x2

    .line 11
    if-eq v0, v1, :cond_0

    .line 12
    .line 13
    check-cast p0, Laawz;

    .line 14
    .line 15
    invoke-virtual {p0}, Laawz;->O()V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 19
    .line 20
    check-cast p0, Lrwk;

    .line 21
    .line 22
    sget-object v0, Lrwk;->a:Lrwk;

    .line 23
    .line 24
    iget v0, p0, Lrwk;->b:I

    .line 25
    .line 26
    or-int/lit8 v0, v0, 0x4

    .line 27
    .line 28
    iput v0, p0, Lrwk;->b:I

    .line 29
    .line 30
    iput p1, p0, Lrwk;->e:I

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    check-cast p0, Laawz;

    .line 34
    .line 35
    invoke-virtual {p0}, Laawz;->O()V

    .line 36
    .line 37
    .line 38
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 39
    .line 40
    check-cast p0, Lrwk;

    .line 41
    .line 42
    sget-object v0, Lrwk;->a:Lrwk;

    .line 43
    .line 44
    iget v0, p0, Lrwk;->b:I

    .line 45
    .line 46
    or-int/2addr v0, v1

    .line 47
    iput v0, p0, Lrwk;->b:I

    .line 48
    .line 49
    iput p1, p0, Lrwk;->d:I

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_1
    iget-object p0, p0, Lrsx;->a:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelV2;

    .line 55
    .line 56
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelV2;->b:Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelViewPager;

    .line 57
    .line 58
    if-eqz v0, :cond_3

    .line 59
    .line 60
    invoke-virtual {v0}, Lcql;->a()I

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    if-eq p1, v0, :cond_3

    .line 65
    .line 66
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelV2;->b:Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelViewPager;

    .line 67
    .line 68
    invoke-virtual {p0, p1}, Lcql;->l(I)V

    .line 69
    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_2
    iget-object p0, p0, Lrsx;->a:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast p0, Laawz;

    .line 75
    .line 76
    invoke-virtual {p0}, Laawz;->O()V

    .line 77
    .line 78
    .line 79
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 80
    .line 81
    check-cast p0, Lrwk;

    .line 82
    .line 83
    sget-object v0, Lrwk;->a:Lrwk;

    .line 84
    .line 85
    iget v0, p0, Lrwk;->b:I

    .line 86
    .line 87
    or-int/2addr v0, v1

    .line 88
    iput v0, p0, Lrwk;->b:I

    .line 89
    .line 90
    iput p1, p0, Lrwk;->c:I

    .line 91
    .line 92
    :cond_3
    :goto_0
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/IntConsumer;)Ljava/util/function/IntConsumer;
    .locals 2

    .line 1
    iget v0, p0, Lrsx;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_0

    .line 10
    .line 11
    invoke-static {p0, p1}, Lj$/util/function/IntConsumer$-CC;->$default$andThen(Ljava/util/function/IntConsumer;Ljava/util/function/IntConsumer;)Ljava/util/function/IntConsumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/IntConsumer$-CC;->$default$andThen(Ljava/util/function/IntConsumer;Ljava/util/function/IntConsumer;)Ljava/util/function/IntConsumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :cond_1
    invoke-static {p0, p1}, Lj$/util/function/IntConsumer$-CC;->$default$andThen(Ljava/util/function/IntConsumer;Ljava/util/function/IntConsumer;)Ljava/util/function/IntConsumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :cond_2
    invoke-static {p0, p1}, Lj$/util/function/IntConsumer$-CC;->$default$andThen(Ljava/util/function/IntConsumer;Ljava/util/function/IntConsumer;)Ljava/util/function/IntConsumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    :goto_0
    return-object p0
.end method
