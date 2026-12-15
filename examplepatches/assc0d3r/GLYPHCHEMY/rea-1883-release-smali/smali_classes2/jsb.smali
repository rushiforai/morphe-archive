.class public final Ljsb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnj;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Lck;


# direct methods
.method public constructor <init>(Ljsa;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljsb;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljsb;->a:Lck;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Ljsc;I)V
    .locals 0

    .line 12
    iput p2, p0, Ljsb;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Ljsb;->a:Lck;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lncp;I)V
    .locals 0

    .line 13
    iput p2, p0, Ljsb;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Ljsb;->a:Lck;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a()V
    .locals 3

    .line 1
    iget v0, p0, Ljsb;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    iget-object p0, p0, Ljsb;->a:Lck;

    .line 7
    .line 8
    if-eq v0, v1, :cond_0

    .line 9
    .line 10
    move-object v0, p0

    .line 11
    check-cast v0, Lncp;

    .line 12
    .line 13
    iget-boolean v2, v0, Lncp;->o:Z

    .line 14
    .line 15
    if-nez v2, :cond_2

    .line 16
    .line 17
    iput-boolean v1, v0, Lncp;->o:Z

    .line 18
    .line 19
    invoke-virtual {v0}, Lncp;->t()Labsy;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-virtual {v0}, Labsy;->d()Leuo;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast p0, Lcom/google/android/libraries/inputmethod/activitytransition/KeyboardActivityResultTrampolineActivity;

    .line 28
    .line 29
    iget-object v0, v0, Leuo;->a:Leuq;

    .line 30
    .line 31
    iget-object v0, v0, Leuq;->iz:Labug;

    .line 32
    .line 33
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    check-cast v0, Lncu;

    .line 38
    .line 39
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/activitytransition/KeyboardActivityResultTrampolineActivity;->p:Lncu;

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    move-object v0, p0

    .line 43
    check-cast v0, Ljsa;

    .line 44
    .line 45
    iget-boolean v2, v0, Ljsa;->o:Z

    .line 46
    .line 47
    if-nez v2, :cond_2

    .line 48
    .line 49
    iput-boolean v1, v0, Ljsa;->o:Z

    .line 50
    .line 51
    invoke-virtual {v0}, Ljsa;->t()Labsy;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    invoke-virtual {v0}, Labsy;->d()Leuo;

    .line 56
    .line 57
    .line 58
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerFavoritePacksReorderActivity;

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_1
    iget-object p0, p0, Ljsb;->a:Lck;

    .line 62
    .line 63
    move-object v0, p0

    .line 64
    check-cast v0, Ljsc;

    .line 65
    .line 66
    iget-boolean v2, v0, Ljsc;->o:Z

    .line 67
    .line 68
    if-nez v2, :cond_2

    .line 69
    .line 70
    iput-boolean v1, v0, Ljsc;->o:Z

    .line 71
    .line 72
    invoke-virtual {v0}, Ljsc;->t()Labsy;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    invoke-virtual {v0}, Labsy;->d()Leuo;

    .line 77
    .line 78
    .line 79
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerPacksManagementActivity;

    .line 80
    .line 81
    :cond_2
    :goto_0
    return-void
.end method
