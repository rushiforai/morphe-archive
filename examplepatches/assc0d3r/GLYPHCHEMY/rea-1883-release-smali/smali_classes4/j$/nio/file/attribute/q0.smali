.class public final synthetic Lj$/nio/file/attribute/q0;
.super Lj$/com/android/tools/r8/c;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final synthetic a:Ljava/nio/file/attribute/UserPrincipalLookupService;


# direct methods
.method public constructor <init>(Ljava/nio/file/attribute/UserPrincipalLookupService;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lj$/nio/file/attribute/q0;->a:Ljava/nio/file/attribute/UserPrincipalLookupService;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic A(Ljava/lang/String;)Lj$/nio/file/attribute/p0;
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/nio/file/attribute/q0;->a:Ljava/nio/file/attribute/UserPrincipalLookupService;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ljava/nio/file/attribute/UserPrincipalLookupService;->lookupPrincipalByName(Ljava/lang/String;)Ljava/nio/file/attribute/UserPrincipal;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Lj$/nio/file/attribute/n0;->a(Ljava/nio/file/attribute/UserPrincipal;)Lj$/nio/file/attribute/p0;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final synthetic equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    iget-object p0, p0, Lj$/nio/file/attribute/q0;->a:Ljava/nio/file/attribute/UserPrincipalLookupService;

    .line 2
    .line 3
    instance-of v0, p1, Lj$/nio/file/attribute/q0;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p1, Lj$/nio/file/attribute/q0;

    .line 8
    .line 9
    iget-object p1, p1, Lj$/nio/file/attribute/q0;->a:Ljava/nio/file/attribute/UserPrincipalLookupService;

    .line 10
    .line 11
    :cond_0
    invoke-virtual {p0, p1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method

.method public final synthetic hashCode()I
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/nio/file/attribute/q0;->a:Ljava/nio/file/attribute/UserPrincipalLookupService;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/Object;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final synthetic z(Ljava/lang/String;)Lj$/nio/file/attribute/c0;
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/nio/file/attribute/q0;->a:Ljava/nio/file/attribute/UserPrincipalLookupService;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ljava/nio/file/attribute/UserPrincipalLookupService;->lookupPrincipalByGroupName(Ljava/lang/String;)Ljava/nio/file/attribute/GroupPrincipal;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Lj$/nio/file/attribute/a0;->a(Ljava/nio/file/attribute/GroupPrincipal;)Lj$/nio/file/attribute/c0;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method
