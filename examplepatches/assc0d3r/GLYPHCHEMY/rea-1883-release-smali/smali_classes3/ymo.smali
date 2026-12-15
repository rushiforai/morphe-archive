.class public final Lymo;
.super Lymr;
.source "PG"


# instance fields
.field public final a:Lwin;

.field private final b:Lymp;


# direct methods
.method private constructor <init>(Lymp;Lwin;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lymr;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lymo;->b:Lymp;

    .line 5
    .line 6
    iput-object p2, p0, Lymo;->a:Lwin;

    .line 7
    .line 8
    return-void
.end method

.method public static c(Lymp;Lwin;)Lymo;
    .locals 2

    .line 1
    iget v0, p0, Lymp;->a:I

    .line 2
    .line 3
    invoke-virtual {p1}, Lwin;->i()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    new-instance v0, Lymo;

    .line 10
    .line 11
    invoke-direct {v0, p0, p1}, Lymo;-><init>(Lymp;Lwin;)V

    .line 12
    .line 13
    .line 14
    return-object v0

    .line 15
    :cond_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 16
    .line 17
    const-string p1, "Key size mismatch"

    .line 18
    .line 19
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    throw p0
.end method


# virtual methods
.method public final synthetic a()Lyds;
    .locals 0

    .line 1
    iget-object p0, p0, Lymo;->b:Lymp;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b()Ljava/lang/Integer;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method
