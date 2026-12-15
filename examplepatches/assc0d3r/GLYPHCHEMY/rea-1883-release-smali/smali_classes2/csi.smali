.class public final Lcsi;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lcsi;

.field public static final b:Lcsi;


# instance fields
.field private final c:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lcsi;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lcsi;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lcsi;->a:Lcsi;

    .line 8
    .line 9
    new-instance v0, Lcsi;

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-direct {v0, v1}, Lcsi;-><init>(I)V

    .line 13
    .line 14
    .line 15
    sput-object v0, Lcsi;->b:Lcsi;

    .line 16
    .line 17
    return-void
.end method

.method private constructor <init>(I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Lcsi;->c:I

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lcsi;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget p0, p0, Lcsi;->c:I

    .line 10
    .line 11
    check-cast p1, Lcsi;

    .line 12
    .line 13
    iget p1, p1, Lcsi;->c:I

    .line 14
    .line 15
    if-eq p0, p1, :cond_1

    .line 16
    .line 17
    :cond_0
    move v0, v2

    .line 18
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 0

    .line 1
    iget p0, p0, Lcsi;->c:I

    .line 2
    .line 3
    mul-int/lit8 p0, p0, 0x1f

    .line 4
    .line 5
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Lcsi;->c:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const-string p0, "JUMP_CUT"

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const-string p0, "DEFAULT"

    .line 9
    .line 10
    :goto_0
    return-object p0
.end method
