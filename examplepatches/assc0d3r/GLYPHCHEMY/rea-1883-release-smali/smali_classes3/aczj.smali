.class public final Laczj;
.super Laczk;
.source "PG"

# interfaces
.implements Ljava/io/Serializable;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Laczk;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method private final readObject(Ljava/io/ObjectInputStream;)V
    .locals 0

    .line 1
    new-instance p0, Ljava/io/InvalidObjectException;

    .line 2
    .line 3
    const-string p1, "Deserialization is supported via proxy only"

    .line 4
    .line 5
    invoke-direct {p0, p1}, Ljava/io/InvalidObjectException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    throw p0
.end method

.method private final writeReplace()Ljava/lang/Object;
    .locals 0

    .line 1
    sget-object p0, Laczi;->a:Laczi;

    .line 2
    .line 3
    return-object p0
.end method


# virtual methods
.method public final a()J
    .locals 2

    .line 1
    sget-object p0, Laczk;->b:Laczk;

    .line 2
    .line 3
    invoke-virtual {p0}, Laczk;->a()J

    .line 4
    .line 5
    .line 6
    move-result-wide v0

    .line 7
    return-wide v0
.end method

.method public final jx()J
    .locals 2

    .line 1
    sget-object p0, Laczk;->b:Laczk;

    .line 2
    .line 3
    invoke-virtual {p0}, Laczk;->jx()J

    .line 4
    .line 5
    .line 6
    move-result-wide v0

    .line 7
    return-wide v0
.end method
