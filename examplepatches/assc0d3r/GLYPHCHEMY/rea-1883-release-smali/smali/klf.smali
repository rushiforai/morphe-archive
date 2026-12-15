.class public final synthetic Lklf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lkli;


# direct methods
.method public synthetic constructor <init>(Lkli;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lklf;->a:Lkli;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 4

    .line 1
    iget-object p0, p0, Lklf;->a:Lkli;

    .line 2
    .line 3
    invoke-virtual {p0}, Lojv;->ag()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lklg;

    .line 8
    .line 9
    invoke-direct {v1, p0}, Lklg;-><init>(Lkli;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    const v3, 0x7f1406a0

    .line 17
    .line 18
    .line 19
    invoke-static {v0, v3, v1, v2}, Lmvo;->c(Landroid/content/Context;ILjava/lang/Runnable;Loki;)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-nez v0, :cond_0

    .line 24
    .line 25
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    const v0, -0x927c7

    .line 30
    .line 31
    .line 32
    const-class v1, Lcom/google/android/apps/inputmethod/libs/translate/ITranslateUiExtension;

    .line 33
    .line 34
    invoke-static {v0, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {p0, v0}, Loki;->O(Lojj;)V

    .line 39
    .line 40
    .line 41
    :cond_0
    return-void
.end method
