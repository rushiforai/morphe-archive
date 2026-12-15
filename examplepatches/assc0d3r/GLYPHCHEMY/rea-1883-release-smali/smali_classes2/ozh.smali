.class public final Lozh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/Iterator;


# instance fields
.field public final a:I

.field private final b:[Landroid/view/inputmethod/CompletionInfo;

.field private final c:Lozj;

.field private d:I

.field private final e:Z

.field private final f:J


# direct methods
.method public constructor <init>([Landroid/view/inputmethod/CompletionInfo;ZIJ)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lozj;

    .line 5
    .line 6
    invoke-direct {v0}, Lozj;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lozh;->c:Lozj;

    .line 10
    .line 11
    iput-object p1, p0, Lozh;->b:[Landroid/view/inputmethod/CompletionInfo;

    .line 12
    .line 13
    iput-boolean p2, p0, Lozh;->e:Z

    .line 14
    .line 15
    iput p3, p0, Lozh;->a:I

    .line 16
    .line 17
    iput-wide p4, p0, Lozh;->f:J

    .line 18
    .line 19
    const/4 p1, 0x0

    .line 20
    iput p1, p0, Lozh;->d:I

    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method public final a()Lozm;
    .locals 7

    .line 1
    invoke-virtual {p0}, Lozh;->hasNext()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    iget-object v0, p0, Lozh;->b:[Landroid/view/inputmethod/CompletionInfo;

    .line 8
    .line 9
    iget v1, p0, Lozh;->d:I

    .line 10
    .line 11
    add-int/lit8 v2, v1, 0x1

    .line 12
    .line 13
    iput v2, p0, Lozh;->d:I

    .line 14
    .line 15
    aget-object v1, v0, v1

    .line 16
    .line 17
    if-eqz v1, :cond_1

    .line 18
    .line 19
    invoke-virtual {v1}, Landroid/view/inputmethod/CompletionInfo;->getLabel()Ljava/lang/CharSequence;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    if-nez v0, :cond_0

    .line 24
    .line 25
    invoke-virtual {v1}, Landroid/view/inputmethod/CompletionInfo;->getText()Ljava/lang/CharSequence;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    :cond_0
    if-eqz v0, :cond_1

    .line 30
    .line 31
    iget-object v6, p0, Lozh;->c:Lozj;

    .line 32
    .line 33
    invoke-virtual {v6}, Lozj;->c()V

    .line 34
    .line 35
    .line 36
    iput-object v0, v6, Lozj;->a:Ljava/lang/CharSequence;

    .line 37
    .line 38
    sget-object v0, Lozl;->d:Lozl;

    .line 39
    .line 40
    iput-object v0, v6, Lozj;->e:Lozl;

    .line 41
    .line 42
    iget-boolean v2, p0, Lozh;->e:Z

    .line 43
    .line 44
    iget v3, p0, Lozh;->a:I

    .line 45
    .line 46
    iget-wide v4, p0, Lozh;->f:J

    .line 47
    .line 48
    new-instance v0, Lozg;

    .line 49
    .line 50
    invoke-direct/range {v0 .. v5}, Lozg;-><init>(Landroid/view/inputmethod/CompletionInfo;ZIJ)V

    .line 51
    .line 52
    .line 53
    iput-object v0, v6, Lozj;->m:Ljava/lang/Object;

    .line 54
    .line 55
    invoke-virtual {v6}, Lozj;->a()Lozm;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    goto :goto_0

    .line 60
    :cond_1
    const/4 p0, 0x0

    .line 61
    :goto_0
    return-object p0

    .line 62
    :cond_2
    new-instance p0, Ljava/util/NoSuchElementException;

    .line 63
    .line 64
    invoke-direct {p0}, Ljava/util/NoSuchElementException;-><init>()V

    .line 65
    .line 66
    .line 67
    throw p0
.end method

.method public final hasNext()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lozh;->b:[Landroid/view/inputmethod/CompletionInfo;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget p0, p0, Lozh;->d:I

    .line 6
    .line 7
    array-length v0, v0

    .line 8
    if-ge p0, v0, :cond_0

    .line 9
    .line 10
    const/4 p0, 0x1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return p0
.end method

.method public final bridge synthetic next()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lozh;->a()Lozm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final remove()V
    .locals 0

    .line 1
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/UnsupportedOperationException;-><init>()V

    .line 4
    .line 5
    .line 6
    throw p0
.end method
