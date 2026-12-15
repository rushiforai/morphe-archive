.class public final Lhai;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Leax;


# static fields
.field public static final a:Lnik;


# instance fields
.field public final b:Landroid/content/Context;

.field private final c:Lwsj;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lnik;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lhai;->a:Lnik;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    iput-object p1, p0, Lhai;->b:Landroid/content/Context;

    .line 9
    .line 10
    new-instance p1, Lfue;

    .line 11
    .line 12
    const/4 v0, 0x6

    .line 13
    invoke-direct {p1, p0, v0}, Lfue;-><init>(Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Lhai;->c:Lwsj;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final b(Lebb;)Leaw;
    .locals 1

    .line 1
    new-instance p1, Lhak;

    .line 2
    .line 3
    iget-object v0, p0, Lhai;->b:Landroid/content/Context;

    .line 4
    .line 5
    iget-object p0, p0, Lhai;->c:Lwsj;

    .line 6
    .line 7
    invoke-direct {p1, v0, p0}, Lhak;-><init>(Landroid/content/Context;Lwsj;)V

    .line 8
    .line 9
    .line 10
    return-object p1
.end method

.method public final c()V
    .locals 0

    .line 1
    return-void
.end method
