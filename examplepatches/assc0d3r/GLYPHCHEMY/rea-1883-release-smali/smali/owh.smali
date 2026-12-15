.class public final Lowh;
.super Ldtk;
.source "PG"

# interfaces
.implements Ldvx;


# instance fields
.field public final b:Lean;

.field public final c:Lqnz;


# direct methods
.method public constructor <init>(Lean;Lqnz;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ldtk;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lowh;->b:Lean;

    .line 5
    .line 6
    iput-object p2, p0, Lowh;->c:Lqnz;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/security/MessageDigest;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lowh;->b:Lean;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lean;->a(Ljava/security/MessageDigest;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    instance-of v0, p1, Lowh;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Lowh;

    .line 6
    .line 7
    iget-object p0, p0, Lowh;->b:Lean;

    .line 8
    .line 9
    iget-object p1, p1, Lowh;->b:Lean;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lean;->equals(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p0, 0x0

    .line 17
    :goto_0
    return p0
.end method

.method public final hashCode()I
    .locals 0

    .line 1
    iget-object p0, p0, Lowh;->b:Lean;

    .line 2
    .line 3
    invoke-virtual {p0}, Lean;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Lowh;->b:Lean;

    .line 6
    .line 7
    const-string v2, "url"

    .line 8
    .line 9
    invoke-virtual {v1}, Lean;->c()Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lowh;->c:Lqnz;

    .line 17
    .line 18
    const-string v1, "featureName"

    .line 19
    .line 20
    iget-object p0, p0, Lqnz;->w:Ljava/lang/String;

    .line 21
    .line 22
    invoke-virtual {v0, v1, p0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    return-object p0
.end method
