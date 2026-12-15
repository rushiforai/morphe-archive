.class public abstract Lxft;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxft;


# instance fields
.field protected final b:Lxyw;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lxfr;

    .line 2
    .line 3
    sget-object v1, Lxyw;->a:Lxyw;

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lxft;-><init>(Lxyw;)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lxft;->a:Lxft;

    .line 9
    .line 10
    return-void
.end method

.method protected constructor <init>(Lxyw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lxft;->b:Lxyw;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public abstract a(Lxyw;I)I
.end method
