.class public final synthetic Lj$/nio/file/attribute/p;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Ljava/nio/file/attribute/FileAttribute;


# instance fields
.field public final synthetic a:B

.field public final synthetic b:Lj$/nio/file/attribute/FileAttribute;


# direct methods
.method public synthetic constructor <init>(Lj$/nio/file/attribute/FileAttribute;B)V
    .locals 0

    .line 1
    iput-byte p2, p0, Lj$/nio/file/attribute/p;->a:B

    .line 2
    .line 3
    iput-object p1, p0, Lj$/nio/file/attribute/p;->b:Lj$/nio/file/attribute/FileAttribute;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic equals(Ljava/lang/Object;)Z
    .locals 2

    .line 1
    iget-byte v0, p0, Lj$/nio/file/attribute/p;->a:B

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-super {p0, p1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object p0, p0, Lj$/nio/file/attribute/p;->b:Lj$/nio/file/attribute/FileAttribute;

    .line 11
    .line 12
    instance-of v0, p1, Lj$/nio/file/attribute/p;

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    move-object v0, p1

    .line 18
    check-cast v0, Lj$/nio/file/attribute/p;

    .line 19
    .line 20
    iget-byte v0, v0, Lj$/nio/file/attribute/p;->a:B

    .line 21
    .line 22
    invoke-static {v0, v1}, Lj$/com/android/tools/r8/a;->a(II)Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    :cond_1
    if-eqz v0, :cond_2

    .line 27
    .line 28
    check-cast p1, Lj$/nio/file/attribute/p;

    .line 29
    .line 30
    iget-byte v0, p1, Lj$/nio/file/attribute/p;->a:B

    .line 31
    .line 32
    invoke-static {v0, v1}, Lj$/com/android/tools/r8/b;->a(II)V

    .line 33
    .line 34
    .line 35
    iget-object p1, p1, Lj$/nio/file/attribute/p;->b:Lj$/nio/file/attribute/FileAttribute;

    .line 36
    .line 37
    :cond_2
    invoke-virtual {p0, p1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    move-result p0

    .line 41
    :goto_0
    return p0
.end method

.method public final synthetic hashCode()I
    .locals 1

    .line 1
    iget-byte v0, p0, Lj$/nio/file/attribute/p;->a:B

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-super {p0}, Ljava/lang/Object;->hashCode()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object p0, p0, Lj$/nio/file/attribute/p;->b:Lj$/nio/file/attribute/FileAttribute;

    .line 11
    .line 12
    invoke-virtual {p0}, Ljava/lang/Object;->hashCode()I

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    :goto_0
    return p0
.end method

.method public final name()Ljava/lang/String;
    .locals 1

    .line 1
    iget-byte v0, p0, Lj$/nio/file/attribute/p;->a:B

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const-string p0, "posix:permissions"

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    iget-object p0, p0, Lj$/nio/file/attribute/p;->b:Lj$/nio/file/attribute/FileAttribute;

    .line 9
    .line 10
    invoke-interface {p0}, Lj$/nio/file/attribute/FileAttribute;->name()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    return-object p0
.end method

.method public final value()Ljava/lang/Object;
    .locals 1

    .line 1
    iget-byte v0, p0, Lj$/nio/file/attribute/p;->a:B

    .line 2
    .line 3
    iget-object p0, p0, Lj$/nio/file/attribute/p;->b:Lj$/nio/file/attribute/FileAttribute;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-interface {p0}, Lj$/nio/file/attribute/FileAttribute;->value()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Ljava/util/Set;

    .line 12
    .line 13
    invoke-static {p0}, Lj$/nio/file/a;->m(Ljava/util/Set;)Ljava/util/Set;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-static {p0}, Lj$/util/DesugarCollections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-interface {p0}, Lj$/nio/file/attribute/FileAttribute;->value()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    :goto_0
    return-object p0
.end method
