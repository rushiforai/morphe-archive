.class public final synthetic Lfdh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcgi;


# instance fields
.field public final synthetic a:Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;

.field public final synthetic b:Ljava/lang/String;


# direct methods
.method public synthetic constructor <init>(Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfdh;->a:Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;

    .line 5
    .line 6
    iput-object p2, p0, Lfdh;->b:Ljava/lang/String;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final i(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 2
    .line 3
    invoke-static {p1, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    iget-object v0, p0, Lfdh;->a:Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;

    .line 8
    .line 9
    iget-object p0, p0, Lfdh;->b:Ljava/lang/String;

    .line 10
    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    iget-object p1, v0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ao:Ljava/util/Set;

    .line 14
    .line 15
    invoke-interface {p1, p0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    iget-object p1, v0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ao:Ljava/util/Set;

    .line 20
    .line 21
    invoke-interface {p1, p0}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    :goto_0
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aJ()V

    .line 25
    .line 26
    .line 27
    const/4 p0, 0x1

    .line 28
    return p0
.end method
