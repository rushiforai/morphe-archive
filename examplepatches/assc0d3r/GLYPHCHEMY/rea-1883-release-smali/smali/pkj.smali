.class public final Lpkj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Luyv;


# static fields
.field static final a:Lomh;

.field public static final b:Lusg;


# instance fields
.field public c:Landroid/view/Window;

.field public final d:Lcdc;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "primes_jank_logging_enabled"

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lpkj;->a:Lomh;

    .line 9
    .line 10
    new-instance v0, Lusg;

    .line 11
    .line 12
    const-string v1, "OnConfigurationChanged"

    .line 13
    .line 14
    invoke-direct {v0, v1}, Lusg;-><init>(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    sput-object v0, Lpkj;->b:Lusg;

    .line 18
    .line 19
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lcdc;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lcdc;-><init>(Lcdh;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lpkj;->d:Lcdc;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final M()Lcdc;
    .locals 0

    .line 1
    iget-object p0, p0, Lpkj;->d:Lcdc;

    .line 2
    .line 3
    return-object p0
.end method

.method public final a(Lcda;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lpkj;->c:Landroid/view/Window;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lpkj;->d:Lcdc;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lcdc;->b(Lcda;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method
