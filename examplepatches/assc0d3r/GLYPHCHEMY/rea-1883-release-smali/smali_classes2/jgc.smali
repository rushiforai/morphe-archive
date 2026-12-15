.class final Ljgc;
.super Lqco;
.source "PG"


# instance fields
.field final synthetic a:Ljgd;


# direct methods
.method public constructor <init>(Ljgd;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljgc;->a:Ljgd;

    .line 5
    .line 6
    invoke-direct {p0}, Lqco;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(I)V
    .locals 5

    .line 1
    sget-object v0, Ljgd;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x3e

    .line 10
    .line 11
    const-string v2, "EmojiEmbeddingIndexModuleImpl.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/search/emoji/search/embedding/impl/EmojiEmbeddingIndexModuleImpl$1"

    .line 14
    .line 15
    const-string v4, "onTrimMemory"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "%s: onTrimMemory with level: %d, clearing cache."

    .line 24
    .line 25
    const-string v2, "EmojiEmbeddingIndexModuleImpl"

    .line 26
    .line 27
    invoke-interface {v0, v1, v2, p1}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 28
    .line 29
    .line 30
    iget-object p0, p0, Ljgc;->a:Ljgd;

    .line 31
    .line 32
    iget-object p0, p0, Ljgd;->d:Ljava/util/Map;

    .line 33
    .line 34
    invoke-interface {p0}, Ljava/util/Map;->clear()V

    .line 35
    .line 36
    .line 37
    return-void
.end method
