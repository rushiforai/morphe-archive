.class public final synthetic Lfpa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnjv;


# instance fields
.field public final synthetic a:Ljava/lang/String;

.field public final synthetic b:Z


# direct methods
.method public synthetic constructor <init>(Ljava/lang/String;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfpa;->a:Ljava/lang/String;

    .line 5
    .line 6
    iput-boolean p2, p0, Lfpa;->b:Z

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(J)Ljava/lang/Object;
    .locals 2

    .line 1
    sget v0, Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;->e:I

    .line 2
    .line 3
    const-wide/16 v0, 0x0

    .line 4
    .line 5
    cmp-long v0, p1, v0

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    new-array p0, p0, [I

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    iget-boolean v0, p0, Lfpa;->b:Z

    .line 14
    .line 15
    iget-object p0, p0, Lfpa;->a:Ljava/lang/String;

    .line 16
    .line 17
    invoke-static {p1, p2, p0, v0}, Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;->nativeFindBadWords(JLjava/lang/String;Z)[I

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    :goto_0
    return-object p0
.end method
