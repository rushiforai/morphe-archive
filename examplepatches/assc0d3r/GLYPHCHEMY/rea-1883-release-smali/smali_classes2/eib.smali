.class public final Leib;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Leib;

.field public static final b:Leib;


# instance fields
.field public final c:Leia;

.field public final d:I


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Leib;

    .line 2
    .line 3
    sget-object v1, Leia;->a:Leia;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Leib;-><init>(Leia;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Leib;->a:Leib;

    .line 10
    .line 11
    new-instance v0, Leib;

    .line 12
    .line 13
    sget-object v1, Leia;->f:Leia;

    .line 14
    .line 15
    const/4 v2, 0x1

    .line 16
    invoke-direct {v0, v1, v2}, Leib;-><init>(Leia;I)V

    .line 17
    .line 18
    .line 19
    sput-object v0, Leib;->b:Leib;

    .line 20
    .line 21
    return-void
.end method

.method public constructor <init>(Leia;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Leib;->c:Leia;

    .line 5
    .line 6
    iput p2, p0, Leib;->d:I

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 12
    .line 13
    .line 14
    move-result-object v3

    .line 15
    if-ne v2, v3, :cond_0

    .line 16
    .line 17
    check-cast p1, Leib;

    .line 18
    .line 19
    iget-object v2, p0, Leib;->c:Leia;

    .line 20
    .line 21
    iget-object v3, p1, Leib;->c:Leia;

    .line 22
    .line 23
    if-ne v2, v3, :cond_0

    .line 24
    .line 25
    iget p0, p0, Leib;->d:I

    .line 26
    .line 27
    iget p1, p1, Leib;->d:I

    .line 28
    .line 29
    if-eq p0, p1, :cond_1

    .line 30
    .line 31
    :cond_0
    move v0, v1

    .line 32
    :cond_1
    return v0
.end method
