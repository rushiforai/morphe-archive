.class public final Lacql;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:[Ljava/lang/String;

.field public b:[Ljava/lang/String;

.field public c:Z


# direct methods
.method public constructor <init>(Lacqm;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p1, Lacqm;->b:Z

    .line 5
    .line 6
    iget-object v0, p1, Lacqm;->c:[Ljava/lang/String;

    .line 7
    .line 8
    iput-object v0, p0, Lacql;->a:[Ljava/lang/String;

    .line 9
    .line 10
    iget-object v0, p1, Lacqm;->d:[Ljava/lang/String;

    .line 11
    .line 12
    iput-object v0, p0, Lacql;->b:[Ljava/lang/String;

    .line 13
    .line 14
    iget-boolean p1, p1, Lacqm;->e:Z

    .line 15
    .line 16
    iput-boolean p1, p0, Lacql;->c:Z

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final varargs a([Lacqk;)V
    .locals 4

    .line 1
    array-length v0, p1

    .line 2
    new-array v1, v0, [Ljava/lang/String;

    .line 3
    .line 4
    const/4 v2, 0x0

    .line 5
    :goto_0
    if-ge v2, v0, :cond_0

    .line 6
    .line 7
    aget-object v3, p1, v2

    .line 8
    .line 9
    iget-object v3, v3, Lacqk;->bb:Ljava/lang/String;

    .line 10
    .line 11
    aput-object v3, v1, v2

    .line 12
    .line 13
    add-int/lit8 v2, v2, 0x1

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iput-object v1, p0, Lacql;->a:[Ljava/lang/String;

    .line 17
    .line 18
    return-void
.end method

.method public final b()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lacql;->c:Z

    .line 3
    .line 4
    return-void
.end method

.method public final varargs c([Lacqv;)V
    .locals 4

    .line 1
    array-length v0, p1

    .line 2
    new-array v1, v0, [Ljava/lang/String;

    .line 3
    .line 4
    const/4 v2, 0x0

    .line 5
    :goto_0
    if-ge v2, v0, :cond_0

    .line 6
    .line 7
    aget-object v3, p1, v2

    .line 8
    .line 9
    iget-object v3, v3, Lacqv;->f:Ljava/lang/String;

    .line 10
    .line 11
    aput-object v3, v1, v2

    .line 12
    .line 13
    add-int/lit8 v2, v2, 0x1

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iput-object v1, p0, Lacql;->b:[Ljava/lang/String;

    .line 17
    .line 18
    return-void
.end method
