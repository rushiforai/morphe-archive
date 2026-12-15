.class public final synthetic Lkkl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkko;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lcom/google/android/apps/inputmethod/libs/autotranslate/AutoTranslatePreferenceFragment;Landroid/content/Context;I)V
    .locals 0

    .line 1
    iput p3, p0, Lkkl;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkkl;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lkkl;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lkkn;Lkko;I)V
    .locals 0

    .line 11
    iput p3, p0, Lkkl;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lkkl;->a:Ljava/lang/Object;

    iput-object p2, p0, Lkkl;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/util/Map;Ljava/util/Map;)V
    .locals 3

    .line 1
    iget v0, p0, Lkkl;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v1, p0, Lkkl;->a:Ljava/lang/Object;

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq v0, v2, :cond_0

    .line 9
    .line 10
    check-cast v1, Lkkn;

    .line 11
    .line 12
    iput-object p1, v1, Lkkn;->c:Ljava/util/Map;

    .line 13
    .line 14
    iput-object p2, v1, Lkkn;->d:Ljava/util/Map;

    .line 15
    .line 16
    iget-object p0, p0, Lkkl;->b:Ljava/lang/Object;

    .line 17
    .line 18
    if-eqz p0, :cond_2

    .line 19
    .line 20
    iget-object p1, v1, Lkkn;->c:Ljava/util/Map;

    .line 21
    .line 22
    iget-object p2, v1, Lkkn;->d:Ljava/util/Map;

    .line 23
    .line 24
    invoke-interface {p0, p1, p2}, Lkko;->a(Ljava/util/Map;Ljava/util/Map;)V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    sget-object p2, Lnqi;->b:Lnqi;

    .line 29
    .line 30
    new-instance v0, Lfeu;

    .line 31
    .line 32
    iget-object p0, p0, Lkkl;->b:Ljava/lang/Object;

    .line 33
    .line 34
    const/16 v2, 0x8

    .line 35
    .line 36
    invoke-direct {v0, p0, p1, v1, v2}, Lfeu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 37
    .line 38
    .line 39
    invoke-interface {p2, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_1
    invoke-interface {p1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    iget-object v0, p0, Lkkl;->a:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast v0, Lkkn;

    .line 50
    .line 51
    iput-object p1, v0, Lkkn;->a:Ljava/util/Set;

    .line 52
    .line 53
    invoke-interface {p2}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    iput-object p1, v0, Lkkn;->b:Ljava/util/Set;

    .line 58
    .line 59
    iget-object p1, v0, Lkkn;->d:Ljava/util/Map;

    .line 60
    .line 61
    if-eqz p1, :cond_2

    .line 62
    .line 63
    iget-object p2, v0, Lkkn;->c:Ljava/util/Map;

    .line 64
    .line 65
    if-eqz p2, :cond_2

    .line 66
    .line 67
    iget-object p0, p0, Lkkl;->b:Ljava/lang/Object;

    .line 68
    .line 69
    if-eqz p0, :cond_2

    .line 70
    .line 71
    invoke-interface {p0, p2, p1}, Lkko;->a(Ljava/util/Map;Ljava/util/Map;)V

    .line 72
    .line 73
    .line 74
    :cond_2
    :goto_0
    return-void
.end method
