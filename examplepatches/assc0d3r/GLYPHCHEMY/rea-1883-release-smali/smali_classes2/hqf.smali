.class final Lhqf;
.super Lojx;
.source "PG"


# instance fields
.field final synthetic a:Lhqg;


# direct methods
.method public constructor <init>(Lhqg;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhqf;->a:Lhqg;

    .line 5
    .line 6
    invoke-direct {p0}, Lojx;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final c(Ljava/lang/Class;Ljava/lang/Class;)V
    .locals 1

    .line 1
    const/4 p1, 0x0

    .line 2
    if-eqz p2, :cond_0

    .line 3
    .line 4
    const-class v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/IJarvisPromptExtension;

    .line 5
    .line 6
    invoke-virtual {v0, p2}, Ljava/lang/Class;->isAssignableFrom(Ljava/lang/Class;)Z

    .line 7
    .line 8
    .line 9
    move-result p2

    .line 10
    if-eqz p2, :cond_0

    .line 11
    .line 12
    const/4 p1, 0x1

    .line 13
    :cond_0
    iget-object p0, p0, Lhqf;->a:Lhqg;

    .line 14
    .line 15
    iput-boolean p1, p0, Lhqg;->m:Z

    .line 16
    .line 17
    return-void
.end method
