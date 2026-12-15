.class public final Ldku;
.super Lpmi;
.source "PG"

# interfaces
.implements Ljyn;


# static fields
.field public static final a:Lj$/time/Duration;

.field public static final b:Locc;


# instance fields
.field public volatile c:Lnyp;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    sget-object v0, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 2
    .line 3
    sput-object v0, Ldku;->a:Lj$/time/Duration;

    .line 4
    .line 5
    new-instance v0, Locc;

    .line 6
    .line 7
    const-string v1, "SpellChecker"

    .line 8
    .line 9
    invoke-direct {v0, v1}, Locc;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    sput-object v0, Ldku;->b:Locc;

    .line 13
    .line 14
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lpmi;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final b()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Ldku;->c:Lnyp;

    .line 3
    .line 4
    return-void
.end method

.method public final hw(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 0

    .line 1
    const/4 p1, 0x0

    .line 2
    iput-object p1, p0, Ldku;->c:Lnyp;

    .line 3
    .line 4
    return-void
.end method
