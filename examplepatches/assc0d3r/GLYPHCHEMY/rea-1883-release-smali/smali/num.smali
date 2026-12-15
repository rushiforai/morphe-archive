.class final Lnum;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcjr;


# virtual methods
.method public final a(Lckz;)V
    .locals 3

    .line 1
    sget-object p0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->l:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lxhd;

    .line 8
    .line 9
    const/16 p1, 0x29

    .line 10
    .line 11
    const-string v0, "EmojiKitchenDatabase.java"

    .line 12
    .line 13
    const-string v1, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase$AutoMigrationSpec1To2"

    .line 14
    .line 15
    const-string v2, "onPostMigrate"

    .line 16
    .line 17
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Lxhd;

    .line 22
    .line 23
    const-string p1, "Completed EmojiKitchenDatabase auto-migration 1 -> 2."

    .line 24
    .line 25
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sget-object p0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 29
    .line 30
    const-string p1, "Completed auto-migration 1 -> 2."

    .line 31
    .line 32
    invoke-virtual {p0, p1}, Locc;->a(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    return-void
.end method
