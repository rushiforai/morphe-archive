.class public abstract Lacyh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/io/Serializable;
.implements Laczq;


# static fields
.field public static final b:Ljava/lang/Object;


# instance fields
.field private transient a:Laczq;

.field protected final c:Ljava/lang/Object;

.field public final d:Ljava/lang/String;

.field public final e:Ljava/lang/String;

.field private final f:Ljava/lang/Class;

.field private final g:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Lacyg;->a:Lacyg;

    .line 2
    .line 3
    sput-object v0, Lacyh;->b:Ljava/lang/Object;

    .line 4
    .line 5
    return-void
.end method

.method protected constructor <init>(Ljava/lang/Object;Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lacyh;->c:Ljava/lang/Object;

    .line 5
    .line 6
    iput-object p2, p0, Lacyh;->f:Ljava/lang/Class;

    .line 7
    .line 8
    iput-object p3, p0, Lacyh;->d:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p4, p0, Lacyh;->e:Ljava/lang/String;

    .line 11
    .line 12
    iput-boolean p5, p0, Lacyh;->g:Z

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final c()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lacyh;->d:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d()Laczq;
    .locals 1

    .line 1
    iget-object v0, p0, Lacyh;->a:Laczq;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lacyh;->h()V

    .line 6
    .line 7
    .line 8
    iput-object p0, p0, Lacyh;->a:Laczq;

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    move-object p0, v0

    .line 12
    :goto_0
    return-object p0
.end method

.method public final e()Laczs;
    .locals 1

    .line 1
    iget-object v0, p0, Lacyh;->f:Ljava/lang/Class;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget-boolean p0, p0, Lacyh;->g:Z

    .line 8
    .line 9
    if-eqz p0, :cond_1

    .line 10
    .line 11
    sget p0, Lacyy;->a:I

    .line 12
    .line 13
    new-instance p0, Lacyq;

    .line 14
    .line 15
    invoke-direct {p0, v0}, Lacyq;-><init>(Ljava/lang/Class;)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_1
    sget p0, Lacyy;->a:I

    .line 20
    .line 21
    new-instance p0, Lacyj;

    .line 22
    .line 23
    invoke-direct {p0, v0}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 24
    .line 25
    .line 26
    :goto_0
    return-object p0
.end method

.method public final varargs g()Ljava/lang/Object;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected abstract h()V
.end method
