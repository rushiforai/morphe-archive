.class final Lngi;
.super Landroid/content/BroadcastReceiver;
.source "PG"


# instance fields
.field final synthetic a:Lngn;


# direct methods
.method public constructor <init>(Lngn;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lngi;->a:Lngn;

    .line 5
    .line 6
    invoke-direct {p0}, Landroid/content/BroadcastReceiver;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final onReceive(Landroid/content/Context;Landroid/content/Intent;)V
    .locals 3

    .line 1
    const-string p1, "android.intent.extra.changed_component_name_list"

    .line 2
    .line 3
    invoke-virtual {p2, p1}, Landroid/content/Intent;->getStringArrayExtra(Ljava/lang/String;)[Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    if-eqz p1, :cond_1

    .line 8
    .line 9
    const/4 p2, 0x0

    .line 10
    :goto_0
    array-length v0, p1

    .line 11
    if-ge p2, v0, :cond_1

    .line 12
    .line 13
    aget-object v0, p1, p2

    .line 14
    .line 15
    const-string v1, "com.google.android.gms.autofill.service.AutofillInputMethodServiceProxy"

    .line 16
    .line 17
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    sget-object p1, Lngn;->b:Lxhg;

    .line 24
    .line 25
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    check-cast p1, Lxhd;

    .line 30
    .line 31
    const/16 p2, 0x78

    .line 32
    .line 33
    const-string v0, "AutofillAccessPointProviderModule.java"

    .line 34
    .line 35
    const-string v1, "com/google/android/libraries/inputmethod/autofill/AutofillAccessPointProviderModule$1"

    .line 36
    .line 37
    const-string v2, "onReceive"

    .line 38
    .line 39
    invoke-interface {p1, v1, v2, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    check-cast p1, Lxhd;

    .line 44
    .line 45
    const-string p2, "Autofill IME component state changed, refreshing registered status."

    .line 46
    .line 47
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    iget-object p0, p0, Lngi;->a:Lngn;

    .line 51
    .line 52
    invoke-virtual {p0}, Lngn;->u()V

    .line 53
    .line 54
    .line 55
    goto :goto_1

    .line 56
    :cond_0
    add-int/lit8 p2, p2, 0x1

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_1
    :goto_1
    return-void
.end method
