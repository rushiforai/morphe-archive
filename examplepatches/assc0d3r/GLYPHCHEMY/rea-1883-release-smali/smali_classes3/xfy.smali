.class final Lxfy;
.super Lxfz;
.source "PG"


# static fields
.field static final a:Lxfz;


# instance fields
.field private final b:Lxgv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lxfy;

    .line 2
    .line 3
    invoke-direct {v0}, Lxfy;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lxfy;->a:Lxfz;

    .line 7
    .line 8
    return-void
.end method

.method private constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Lxfz;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lxge;

    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    invoke-direct {v0, p0, v1}, Lxge;-><init>(Lxfy;I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lxfy;->b:Lxgv;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Iterable;)Lxgo;
    .locals 1

    .line 1
    new-instance v0, Lxgk;

    .line 2
    .line 3
    iget-object p0, p0, Lxfy;->b:Lxgv;

    .line 4
    .line 5
    invoke-static {p1, p0}, Lxgo;->d(Ljava/lang/Iterable;Lxgv;)Lxdn;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-direct {v0, p1, p0}, Lxgk;-><init>(Lxdn;Lxgv;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method
