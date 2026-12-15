.class final Lfjb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:I

.field final synthetic b:I

.field final synthetic c:Ljava/lang/Runnable;

.field final synthetic d:Lfjc;


# direct methods
.method public constructor <init>(Lfjc;IILjava/lang/Runnable;)V
    .locals 0

    .line 1
    iput p2, p0, Lfjb;->a:I

    .line 2
    .line 3
    iput p3, p0, Lfjb;->b:I

    .line 4
    .line 5
    iput-object p4, p0, Lfjb;->c:Ljava/lang/Runnable;

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lfjb;->d:Lfjc;

    .line 11
    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    sget-object v0, Lfjc;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v4, 0x13b

    .line 8
    .line 9
    const-string v5, "AgenticDictationOnboardingManager.java"

    .line 10
    .line 11
    const-string v1, "Failed to check if should show edits in situ edu"

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/extension/AgenticDictationOnboardingManager$4"

    .line 14
    .line 15
    const-string v3, "onFailure"

    .line 16
    .line 17
    move-object v6, p1

    .line 18
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 19
    .line 20
    .line 21
    iget p1, p0, Lfjb;->a:I

    .line 22
    .line 23
    iget-object v0, p0, Lfjb;->d:Lfjc;

    .line 24
    .line 25
    iget v0, v0, Lfjc;->h:I

    .line 26
    .line 27
    if-ne p1, v0, :cond_0

    .line 28
    .line 29
    iget-object p0, p0, Lfjb;->c:Ljava/lang/Runnable;

    .line 30
    .line 31
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 32
    .line 33
    .line 34
    :cond_0
    return-void
.end method

.method public final bridge synthetic b(Ljava/lang/Object;)V
    .locals 6

    .line 1
    iget v0, p0, Lfjb;->a:I

    .line 2
    .line 3
    check-cast p1, Ljava/lang/Boolean;

    .line 4
    .line 5
    iget-object v1, p0, Lfjb;->d:Lfjc;

    .line 6
    .line 7
    iget v2, v1, Lfjc;->h:I

    .line 8
    .line 9
    if-ne v0, v2, :cond_1

    .line 10
    .line 11
    sget-object v0, Lfjc;->a:Lxhg;

    .line 12
    .line 13
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lxhd;

    .line 18
    .line 19
    const/16 v2, 0x131

    .line 20
    .line 21
    const-string v3, "AgenticDictationOnboardingManager.java"

    .line 22
    .line 23
    const-string v4, "com/google/android/apps/inputmethod/libs/agenticdictation/extension/AgenticDictationOnboardingManager$4"

    .line 24
    .line 25
    const-string v5, "onSuccess"

    .line 26
    .line 27
    invoke-interface {v0, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Lxhd;

    .line 32
    .line 33
    const-string v2, "shouldShowEditsInSituEdu resolved to: %b"

    .line 34
    .line 35
    invoke-interface {v0, v2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 39
    .line 40
    .line 41
    move-result p1

    .line 42
    if-eqz p1, :cond_0

    .line 43
    .line 44
    iget p1, p0, Lfjb;->b:I

    .line 45
    .line 46
    invoke-virtual {v1, p1}, Lfjc;->d(I)V

    .line 47
    .line 48
    .line 49
    :cond_0
    iget-object p0, p0, Lfjb;->c:Ljava/lang/Runnable;

    .line 50
    .line 51
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 52
    .line 53
    .line 54
    :cond_1
    return-void
.end method
