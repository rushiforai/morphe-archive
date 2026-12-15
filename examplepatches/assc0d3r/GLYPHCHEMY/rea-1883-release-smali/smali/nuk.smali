.class final Lnuk;
.super Lcii;
.source "PG"


# instance fields
.field final synthetic a:Ljava/lang/String;


# direct methods
.method public constructor <init>(Ljava/lang/String;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lnuk;->a:Ljava/lang/String;

    .line 2
    .line 3
    invoke-direct {p0}, Lcii;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lckz;)V
    .locals 2

    .line 1
    const-string v0, "PRAGMA cache_size = -512"

    .line 2
    .line 3
    invoke-interface {p1, v0}, Lckz;->g(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 7
    .line 8
    invoke-interface {p1}, Lckz;->a()I

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    const-string v1, "Opened database: %s (schemaVersion=%d)."

    .line 17
    .line 18
    iget-object p0, p0, Lnuk;->a:Ljava/lang/String;

    .line 19
    .line 20
    invoke-virtual {v0, v1, p0, p1}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final e(Lckz;)V
    .locals 2

    .line 1
    sget-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 2
    .line 3
    invoke-interface {p1}, Lckz;->a()I

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    const-string v1, "Created database: %s (schemaVersion=%d)."

    .line 12
    .line 13
    iget-object p0, p0, Lnuk;->a:Ljava/lang/String;

    .line 14
    .line 15
    invoke-virtual {v0, v1, p0, p1}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final f(Lckz;)V
    .locals 2

    .line 1
    sget-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 2
    .line 3
    invoke-interface {p1}, Lckz;->a()I

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    const-string v1, "Triggered destructive migration: %s (schemaVersion=%d)."

    .line 12
    .line 13
    iget-object p0, p0, Lnuk;->a:Ljava/lang/String;

    .line 14
    .line 15
    invoke-virtual {v0, v1, p0, p1}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method
