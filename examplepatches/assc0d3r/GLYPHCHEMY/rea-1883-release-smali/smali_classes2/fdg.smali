.class public final synthetic Lfdg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbe;


# instance fields
.field public final synthetic a:Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;


# direct methods
.method public synthetic constructor <init>(Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfdg;->a:Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;Landroid/os/Bundle;)V
    .locals 6

    .line 1
    const-string p1, "word"

    .line 2
    .line 3
    invoke-virtual {p2, p1}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    const-string v0, "phrases"

    .line 8
    .line 9
    invoke-virtual {p2, v0}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    if-eqz p1, :cond_4

    .line 14
    .line 15
    if-nez p2, :cond_0

    .line 16
    .line 17
    sget-object p2, Lxed;->a:Lwyx;

    .line 18
    .line 19
    :cond_0
    iget-object p0, p0, Lfdg;->a:Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;

    .line 20
    .line 21
    invoke-virtual {p0}, Lac;->w()Landroid/content/Context;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    if-eqz v0, :cond_4

    .line 26
    .line 27
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aq:Ljava/util/Set;

    .line 28
    .line 29
    invoke-static {}, Lnrp;->O()I

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    invoke-interface {v1, p1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    const/4 v4, 0x1

    .line 38
    if-eqz v3, :cond_1

    .line 39
    .line 40
    new-array p2, v4, [Ljava/lang/Object;

    .line 41
    .line 42
    const/4 v1, 0x0

    .line 43
    aput-object p1, p2, v1

    .line 44
    .line 45
    const p1, 0x7f140c69

    .line 46
    .line 47
    .line 48
    invoke-virtual {p0, p1, p2}, Lac;->T(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    invoke-static {v0, p0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aL(Landroid/content/Context;Ljava/lang/CharSequence;)V

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_1
    invoke-interface {v1}, Ljava/util/Set;->size()I

    .line 57
    .line 58
    .line 59
    move-result v3

    .line 60
    if-lt v3, v2, :cond_2

    .line 61
    .line 62
    invoke-virtual {p0, v2}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aM(I)V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_2
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    const-class v3, Lsjz;

    .line 71
    .line 72
    invoke-virtual {v0, v3}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    check-cast v0, Lsjz;

    .line 77
    .line 78
    if-eqz v0, :cond_3

    .line 79
    .line 80
    sget-object v3, Lsji;->u:Lsji;

    .line 81
    .line 82
    new-instance v5, Ljvm;

    .line 83
    .line 84
    invoke-direct {v5, p1, p2, v2, v4}, Ljvm;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 85
    .line 86
    .line 87
    const-class p2, Lsic;

    .line 88
    .line 89
    invoke-interface {v0, v3, p2, v5}, Lsjz;->n(Lsji;Ljava/lang/Class;Lwqz;)V

    .line 90
    .line 91
    .line 92
    :cond_3
    invoke-static {v1, p1}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aI(Ljava/util/Set;Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    iget-object p2, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->am:Ljava/util/Set;

    .line 96
    .line 97
    invoke-static {p2, p1}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aI(Ljava/util/Set;Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    iget-object p2, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->an:Ljava/util/Set;

    .line 101
    .line 102
    invoke-interface {p2, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 103
    .line 104
    .line 105
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aK()V

    .line 106
    .line 107
    .line 108
    :cond_4
    :goto_0
    return-void
.end method
