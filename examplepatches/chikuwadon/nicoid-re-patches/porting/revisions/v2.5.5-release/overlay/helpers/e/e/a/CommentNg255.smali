.class public final Le/e/a/CommentNg255;
.super Ljava/lang/Object;
.source "CommentNg255.java"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Le/e/a/CommentNg255$Batch;,
        Le/e/a/CommentNg255$Rules;
    }
.end annotation


# static fields
.field private static final COLORS:[Ljava/lang/String;

.field private static final FONT:[Ljava/lang/String;

.field private static final KEY:Ljava/lang/String; = "saveNGList"

.field private static final POS:[Ljava/lang/String;

.field private static final SIZE:[Ljava/lang/String;

.field private static final batches:Ljava/util/WeakHashMap;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/WeakHashMap<",
            "Ljava/lang/Object;",
            "Le/e/a/CommentNg255$Batch;",
            ">;"
        }
    .end annotation
.end field

.field private static handler:Landroid/os/Handler;

.field private static final listener:Landroid/content/SharedPreferences$OnSharedPreferenceChangeListener;

.field static final refresh:Ljava/lang/Runnable;

.field private static final rules:Ljava/util/WeakHashMap;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/WeakHashMap<",
            "Landroid/content/SharedPreferences;",
            "Le/e/a/CommentNg255$Rules;",
            ">;"
        }
    .end annotation
.end field


# direct methods
.method static constructor <clinit>()V
    .registers 6

    .line 13
    const-string v0, "white red pink orange yellow green cyan blue purple black white2 red2 pink2 orange2 yellow2 green2 cyan2 blue2 purple2 black2"

    const-string v1, " "

    invoke-virtual {v0, v1}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    move-result-object v0

    sput-object v0, Le/e/a/CommentNg255;->COLORS:[Ljava/lang/String;

    .line 14
    const/4 v0, 0x3

    new-array v1, v0, [Ljava/lang/String;

    const-string v2, "naka"

    const/4 v3, 0x0

    aput-object v2, v1, v3

    const-string v2, "shita"

    const/4 v4, 0x1

    aput-object v2, v1, v4

    const-string v2, "ue"

    const/4 v5, 0x2

    aput-object v2, v1, v5

    sput-object v1, Le/e/a/CommentNg255;->POS:[Ljava/lang/String;

    new-array v1, v0, [Ljava/lang/String;

    const-string v2, "medium"

    aput-object v2, v1, v3

    const-string v2, "small"

    aput-object v2, v1, v4

    const-string v2, "big"

    aput-object v2, v1, v5

    sput-object v1, Le/e/a/CommentNg255;->SIZE:[Ljava/lang/String;

    new-array v0, v0, [Ljava/lang/String;

    const-string v1, "defont"

    aput-object v1, v0, v3

    const-string v1, "mincho"

    aput-object v1, v0, v4

    const-string v1, "gothic"

    aput-object v1, v0, v5

    sput-object v0, Le/e/a/CommentNg255;->FONT:[Ljava/lang/String;

    .line 54
    new-instance v0, Ljava/util/WeakHashMap;

    invoke-direct {v0}, Ljava/util/WeakHashMap;-><init>()V

    sput-object v0, Le/e/a/CommentNg255;->batches:Ljava/util/WeakHashMap;

    .line 55
    new-instance v0, Ljava/util/WeakHashMap;

    invoke-direct {v0}, Ljava/util/WeakHashMap;-><init>()V

    sput-object v0, Le/e/a/CommentNg255;->rules:Ljava/util/WeakHashMap;

    .line 56
    new-instance v0, Le/e/a/CommentNg255$1;

    invoke-direct {v0}, Le/e/a/CommentNg255$1;-><init>()V

    sput-object v0, Le/e/a/CommentNg255;->listener:Landroid/content/SharedPreferences$OnSharedPreferenceChangeListener;

    .line 72
    new-instance v0, Le/e/a/CommentNg255$2;

    invoke-direct {v0}, Le/e/a/CommentNg255$2;-><init>()V

    sput-object v0, Le/e/a/CommentNg255;->refresh:Ljava/lang/Runnable;

    .line 92
    return-void
.end method

.method public constructor <init>()V
    .registers 1

    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method static synthetic access$0()Ljava/util/WeakHashMap;
    .registers 1

    .line 55
    sget-object v0, Le/e/a/CommentNg255;->rules:Ljava/util/WeakHashMap;

    return-object v0
.end method

.method static synthetic access$1()Ljava/util/WeakHashMap;
    .registers 1

    .line 54
    sget-object v0, Le/e/a/CommentNg255;->batches:Ljava/util/WeakHashMap;

    return-object v0
.end method

.method static synthetic access$2(Ljava/lang/Object;Le/e/a/CommentNg255$Batch;)Le/e/a/CommentNg255$Batch;
    .registers 2

    .line 106
    invoke-static {p0, p1}, Le/e/a/CommentNg255;->refilter(Ljava/lang/Object;Le/e/a/CommentNg255$Batch;)Le/e/a/CommentNg255$Batch;

    move-result-object p0

    return-object p0
.end method

.method static synthetic access$3(Le/e/a/NicolivePlayerFrame;Le/e/a/NicoliveNg;)V
    .registers 2

    .line 93
    invoke-static {p0, p1}, Le/e/a/CommentNg255;->prune(Le/e/a/NicolivePlayerFrame;Le/e/a/NicoliveNg;)V

    return-void
.end method

.method public static declared-synchronized applicable(Ljava/lang/Object;Ljava/util/ArrayList;)Z
    .registers 4

    const-class v0, Le/e/a/CommentNg255;

    monitor-enter v0

    .line 125
    :try_start_0
    sget-object v1, Le/e/a/CommentNg255;->batches:Ljava/util/WeakHashMap;

    invoke-virtual {v1, p0}, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, Le/e/a/CommentNg255$Batch;

    if-eqz p0, :cond_0

    iget-object p0, p0, Le/e/a/CommentNg255$Batch;->visible:Ljava/util/ArrayList;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    if-eq p1, p0, :cond_0

    monitor-exit v0

    const/4 p0, 0x0

    return p0

    :cond_0
    monitor-exit v0

    const/4 p0, 0x1

    return p0

    .line 125
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    throw p0

    :catchall_0
    move-exception p0

    goto :goto_0
.end method

.method public static commands(Le/e/a/NicoliveData$Chat;)Ljava/lang/String;
    .registers 4

    .line 131
    nop

    .line 132
    iget v0, p0, Le/e/a/NicoliveData$Chat;->ngFlags255:I

    and-int/lit8 v0, v0, 0x1

    const-string v1, ""

    if-eqz v0, :cond_0

    sget-object v0, Le/e/a/CommentNg255;->POS:[Ljava/lang/String;

    iget v2, p0, Le/e/a/NicoliveData$Chat;->position:I

    invoke-static {v0, v2}, Le/e/a/CommentNg255;->en([Ljava/lang/String;I)Ljava/lang/String;

    move-result-object v0

    invoke-static {v1, v0}, Le/e/a/CommentNg255;->join(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 133
    :cond_0
    iget v0, p0, Le/e/a/NicoliveData$Chat;->ngFlags255:I

    and-int/lit8 v0, v0, 0x2

    if-eqz v0, :cond_1

    sget-object v0, Le/e/a/CommentNg255;->SIZE:[Ljava/lang/String;

    iget v2, p0, Le/e/a/NicoliveData$Chat;->size:I

    invoke-static {v0, v2}, Le/e/a/CommentNg255;->en([Ljava/lang/String;I)Ljava/lang/String;

    move-result-object v0

    invoke-static {v1, v0}, Le/e/a/CommentNg255;->join(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 134
    :cond_1
    iget-object v0, p0, Le/e/a/NicoliveData$Chat;->ngColor255:Ljava/lang/String;

    invoke-static {v1, v0}, Le/e/a/CommentNg255;->join(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 135
    iget v1, p0, Le/e/a/NicoliveData$Chat;->ngFlags255:I

    and-int/lit8 v1, v1, 0x4

    if-eqz v1, :cond_2

    sget-object v1, Le/e/a/CommentNg255;->FONT:[Ljava/lang/String;

    iget v2, p0, Le/e/a/NicoliveData$Chat;->ngFont255:I

    invoke-static {v1, v2}, Le/e/a/CommentNg255;->en([Ljava/lang/String;I)Ljava/lang/String;

    move-result-object v1

    invoke-static {v0, v1}, Le/e/a/CommentNg255;->join(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 136
    :cond_2
    iget-boolean p0, p0, Le/e/a/NicoliveData$Chat;->translucent:Z

    if-eqz p0, :cond_3

    const-string p0, "translucent"

    invoke-static {v0, p0}, Le/e/a/CommentNg255;->join(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 137
    :cond_3
    return-object v0
.end method

.method private static declared-synchronized current(Landroid/content/SharedPreferences;)Le/e/a/CommentNg255$Rules;
    .registers 5

    const-class v0, Le/e/a/CommentNg255;

    monitor-enter v0

    .line 67
    :try_start_0
    sget-object v1, Le/e/a/CommentNg255;->rules:Ljava/util/WeakHashMap;

    invoke-virtual {v1, p0}, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Le/e/a/CommentNg255$Rules;

    if-nez v1, :cond_0

    .line 68
    sget-object v1, Le/e/a/CommentNg255;->listener:Landroid/content/SharedPreferences$OnSharedPreferenceChangeListener;

    invoke-interface {p0, v1}, Landroid/content/SharedPreferences;->registerOnSharedPreferenceChangeListener(Landroid/content/SharedPreferences$OnSharedPreferenceChangeListener;)V

    .line 69
    new-instance v1, Le/e/a/CommentNg255$Rules;

    const-string v2, "saveNGList"

    const-string v3, "{}"

    invoke-interface {p0, v2, v3}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-direct {v1, v2}, Le/e/a/CommentNg255$Rules;-><init>(Ljava/lang/String;)V

    sget-object v2, Le/e/a/CommentNg255;->rules:Ljava/util/WeakHashMap;

    invoke-virtual {v2, p0, v1}, Ljava/util/WeakHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 70
    :cond_0
    monitor-exit v0

    return-object v1

    .line 66
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    throw p0

    :catchall_0
    move-exception p0

    goto :goto_0
.end method

.method static en([Ljava/lang/String;I)Ljava/lang/String;
    .registers 3

    .line 128
    if-ltz p1, :cond_0

    array-length v0, p0

    if-ge p1, v0, :cond_0

    aget-object p0, p0, p1

    goto :goto_0

    :cond_0
    const/4 p0, 0x0

    :goto_0
    return-object p0
.end method

.method private static escape(Ljava/lang/String;)Ljava/lang/String;
    .registers 3

    .line 181
    const-string v0, "&"

    const-string v1, "&amp;"

    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method public static declared-synchronized filter(Ljava/lang/Object;Ljava/util/ArrayList;Ljava/lang/Object;)Ljava/util/ArrayList;
    .registers 7

    const-class v0, Le/e/a/CommentNg255;

    monitor-enter v0

    .line 119
    :try_start_0
    invoke-static {p0}, Le/e/a/CommentNg255;->prefs(Ljava/lang/Object;)Landroid/content/SharedPreferences;

    move-result-object v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 120
    if-nez v1, :cond_0

    monitor-exit v0

    return-object p1

    .line 121
    :cond_0
    :try_start_1
    invoke-static {v1}, Le/e/a/CommentNg255;->current(Landroid/content/SharedPreferences;)Le/e/a/CommentNg255$Rules;

    move-result-object v1

    invoke-virtual {v1, p1}, Le/e/a/CommentNg255$Rules;->visible(Ljava/util/ArrayList;)Ljava/util/ArrayList;

    move-result-object v1

    .line 122
    sget-object v2, Le/e/a/CommentNg255;->batches:Ljava/util/WeakHashMap;

    new-instance v3, Le/e/a/CommentNg255$Batch;

    invoke-direct {v3, p1, v1, p2}, Le/e/a/CommentNg255$Batch;-><init>(Ljava/util/ArrayList;Ljava/util/ArrayList;Ljava/lang/Object;)V

    invoke-virtual {v2, p0, v3}, Ljava/util/WeakHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 123
    monitor-exit v0

    return-object v1

    .line 118
    :goto_0
    :try_start_2
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    throw p0

    :catchall_0
    move-exception p0

    goto :goto_0
.end method

.method static join(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    .registers 3

    .line 129
    if-eqz p1, :cond_1

    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v0

    if-nez v0, :cond_0

    move-object p0, p1

    goto :goto_0

    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p0

    invoke-direct {v0, p0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string p0, " "

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    :cond_1
    :goto_0
    return-object p0
.end method

.method public static live(Le/e/a/NicoliveNg;Le/e/a/NicoliveData$Chat;)Z
    .registers 9

    .line 141
    iget-object p0, p0, Le/e/a/NicoliveNg;->ngRules255:Le/e/a/CommentNg255$Rules;

    .line 142
    const/4 v0, 0x0

    if-eqz p0, :cond_8

    iget-object v1, p0, Le/e/a/CommentNg255$Rules;->cmd:Ljava/util/ArrayList;

    invoke-virtual {v1}, Ljava/util/ArrayList;->isEmpty()Z

    move-result v1

    if-nez v1, :cond_8

    .line 144
    iget-boolean v1, p0, Le/e/a/CommentNg255$Rules;->all:Z

    const/4 v2, 0x1

    if-eqz v1, :cond_2

    iget-object v1, p1, Le/e/a/NicoliveData$Chat;->ngColor255:Ljava/lang/String;

    if-nez v1, :cond_1

    iget v1, p1, Le/e/a/NicoliveData$Chat;->ngFlags255:I

    and-int/2addr v1, v2

    if-eqz v1, :cond_0

    sget-object v1, Le/e/a/CommentNg255;->POS:[Ljava/lang/String;

    iget v3, p1, Le/e/a/NicoliveData$Chat;->position:I

    invoke-static {v1, v3}, Le/e/a/CommentNg255;->en([Ljava/lang/String;I)Ljava/lang/String;

    move-result-object v1

    if-nez v1, :cond_1

    .line 145
    :cond_0
    iget v1, p1, Le/e/a/NicoliveData$Chat;->ngFlags255:I

    and-int/lit8 v1, v1, 0x2

    if-eqz v1, :cond_2

    sget-object v1, Le/e/a/CommentNg255;->SIZE:[Ljava/lang/String;

    iget v3, p1, Le/e/a/NicoliveData$Chat;->size:I

    invoke-static {v1, v3}, Le/e/a/CommentNg255;->en([Ljava/lang/String;I)Ljava/lang/String;

    move-result-object v1

    if-eqz v1, :cond_2

    :cond_1
    return v2

    .line 146
    :cond_2
    iget-object v1, p1, Le/e/a/NicoliveData$Chat;->ngMail255:Ljava/lang/String;

    if-nez v1, :cond_3

    invoke-static {p1}, Le/e/a/CommentNg255;->commands(Le/e/a/NicoliveData$Chat;)Ljava/lang/String;

    move-result-object v1

    iput-object v1, p1, Le/e/a/NicoliveData$Chat;->ngMail255:Ljava/lang/String;

    .line 147
    :cond_3
    iget-object v1, p1, Le/e/a/NicoliveData$Chat;->ngMail255:Ljava/lang/String;

    iget-object v3, p0, Le/e/a/CommentNg255$Rules;->cmd:Ljava/util/ArrayList;

    invoke-static {v1, v3}, Le/e/a/CommentNg255$Rules;->matches(Ljava/lang/String;Ljava/util/ArrayList;)Z

    move-result v1

    if-eqz v1, :cond_4

    return v2

    .line 149
    :cond_4
    iget-object v1, p1, Le/e/a/NicoliveData$Chat;->ngColor255:Ljava/lang/String;

    if-eqz v1, :cond_7

    iget-object v1, p1, Le/e/a/NicoliveData$Chat;->ngColor255:Ljava/lang/String;

    const-string v3, "#"

    invoke-virtual {v1, v3}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_7

    .line 150
    const/4 v1, 0x0

    :goto_0
    iget-object v4, p0, Le/e/a/CommentNg255$Rules;->cmd:Ljava/util/ArrayList;

    invoke-virtual {v4}, Ljava/util/ArrayList;->size()I

    move-result v4

    if-lt v1, v4, :cond_5

    goto :goto_1

    .line 151
    :cond_5
    iget-object v4, p0, Le/e/a/CommentNg255$Rules;->cmd:Ljava/util/ArrayList;

    invoke-virtual {v4, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/String;

    .line 152
    invoke-virtual {v4, v3}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v5

    if-eqz v5, :cond_6

    iget-object v5, p1, Le/e/a/NicoliveData$Chat;->ngColor255:Ljava/lang/String;

    sget-object v6, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    invoke-virtual {v4, v6}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v5, v4}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_6

    return v2

    .line 150
    :cond_6
    add-int/lit8 v1, v1, 0x1

    goto :goto_0

    .line 155
    :cond_7
    :goto_1
    return v0

    .line 142
    :cond_8
    return v0
.end method

.method static declared-synchronized main()Landroid/os/Handler;
    .registers 3

    const-class v0, Le/e/a/CommentNg255;

    monitor-enter v0

    .line 65
    :try_start_0
    sget-object v1, Le/e/a/CommentNg255;->handler:Landroid/os/Handler;

    if-nez v1, :cond_0

    new-instance v1, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v2

    invoke-direct {v1, v2}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    sput-object v1, Le/e/a/CommentNg255;->handler:Landroid/os/Handler;

    :cond_0
    sget-object v1, Le/e/a/CommentNg255;->handler:Landroid/os/Handler;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    monitor-exit v0

    return-object v1

    .line 65
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    throw v1

    :catchall_0
    move-exception v1

    goto :goto_0
.end method

.method public static declared-synchronized mutation(Landroid/content/SharedPreferences;Le/e/a/h0;Z)V
    .registers 21

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move/from16 v2, p2

    const-class v3, Le/e/a/CommentNg255;

    monitor-enter v3

    .line 159
    if-eqz v0, :cond_b

    if-eqz v1, :cond_b

    :try_start_0
    iget v4, v1, Le/e/a/h0;->a:I

    if-ltz v4, :cond_b

    iget v4, v1, Le/e/a/h0;->a:I

    const/4 v5, 0x2

    if-gt v4, v5, :cond_b

    iget-object v4, v1, Le/e/a/h0;->b:Ljava/lang/String;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    if-eqz v4, :cond_b

    .line 161
    :try_start_1
    const-string v4, "saveNGList"

    const/4 v6, 0x0

    invoke-interface {v0, v4, v6}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    .line 162
    if-eqz v4, :cond_0

    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    move-result v7

    if-nez v7, :cond_0

    new-instance v7, Lorg/json/JSONObject;

    invoke-direct {v7, v4}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V

    goto :goto_0

    :cond_0
    new-instance v7, Lorg/json/JSONObject;

    invoke-direct {v7}, Lorg/json/JSONObject;-><init>()V

    .line 163
    :goto_0
    const-string v4, "data"

    invoke-virtual {v7, v4}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v4

    if-nez v4, :cond_1

    new-instance v4, Lorg/json/JSONObject;

    invoke-direct {v4}, Lorg/json/JSONObject;-><init>()V

    const-string v8, "data"

    invoke-virtual {v7, v8, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    .line 164
    :cond_1
    const-string v8, "items"

    invoke-virtual {v4, v8}, Lorg/json/JSONObject;->optJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    move-result-object v8

    if-nez v8, :cond_2

    new-instance v8, Lorg/json/JSONArray;

    invoke-direct {v8}, Lorg/json/JSONArray;-><init>()V

    .line 165
    :cond_2
    iget v9, v1, Le/e/a/h0;->a:I

    const/4 v10, 0x1

    if-nez v9, :cond_3

    const-string v9, "word"

    goto :goto_1

    :cond_3
    iget v9, v1, Le/e/a/h0;->a:I

    if-ne v9, v10, :cond_4

    const-string v9, "command"

    goto :goto_1

    :cond_4
    const-string v9, "id"

    .line 166
    :goto_1
    new-instance v11, Lorg/json/JSONArray;

    invoke-direct {v11}, Lorg/json/JSONArray;-><init>()V

    .line 167
    const/4 v12, 0x0

    const/4 v13, 0x0

    const/4 v14, 0x0

    :goto_2
    invoke-virtual {v8}, Lorg/json/JSONArray;->length()I

    move-result v15
    :try_end_1
    .catch Lorg/json/JSONException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    if-lt v13, v15, :cond_7

    .line 175
    if-ne v2, v14, :cond_5

    monitor-exit v3

    return-void

    .line 176
    :cond_5
    if-eqz v2, :cond_6

    :try_start_2
    new-instance v2, Lorg/json/JSONObject;

    invoke-direct {v2}, Lorg/json/JSONObject;-><init>()V

    const-string v5, "type"

    invoke-virtual {v2, v5, v9}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v2

    const-string v5, "source"

    iget-object v1, v1, Le/e/a/h0;->b:Ljava/lang/String;

    invoke-static {v1}, Le/e/a/CommentNg255;->escape(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v2, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v1

    invoke-virtual {v11, v1}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;

    .line 177
    :cond_6
    const-string v1, "items"

    invoke-virtual {v4, v1, v11}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    .line 178
    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "saveNGList"

    invoke-virtual {v7}, Lorg/json/JSONObject;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    goto :goto_5

    .line 168
    :cond_7
    invoke-virtual {v8, v13}, Lorg/json/JSONArray;->opt(I)Ljava/lang/Object;

    move-result-object v15

    const/16 v16, 0x2

    instance-of v5, v15, Lorg/json/JSONObject;

    if-eqz v5, :cond_8

    move-object v5, v15

    check-cast v5, Lorg/json/JSONObject;

    goto :goto_3

    :cond_8
    move-object v5, v6

    .line 169
    :goto_3
    if-eqz v5, :cond_9

    const-string v6, "type"

    invoke-virtual {v5, v6}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v6

    invoke-virtual {v9, v6}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    move-result v6

    if-eqz v6, :cond_9

    .line 170
    new-instance v6, Le/e/a/h0;

    const/16 v17, 0x1

    const/4 v10, 0x3

    new-array v10, v10, [Ljava/lang/String;

    aput-object v9, v10, v12

    const-string v12, "source"

    invoke-virtual {v5, v12}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    aput-object v5, v10, v17

    const-string v5, "0"

    aput-object v5, v10, v16

    invoke-direct {v6, v10}, Le/e/a/h0;-><init>([Ljava/lang/String;)V

    .line 171
    iget-object v5, v1, Le/e/a/h0;->b:Ljava/lang/String;

    iget-object v6, v6, Le/e/a/h0;->b:Ljava/lang/String;

    invoke-virtual {v5, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v5

    if-eqz v5, :cond_a

    const/4 v14, 0x1

    if-nez v2, :cond_a

    goto :goto_4

    .line 169
    :cond_9
    const/16 v17, 0x1

    .line 173
    :cond_a
    invoke-virtual {v11, v15}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;
    :try_end_2
    .catch Lorg/json/JSONException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 167
    :goto_4
    add-int/lit8 v13, v13, 0x1

    const/4 v5, 0x2

    const/4 v6, 0x0

    const/4 v10, 0x1

    const/4 v12, 0x0

    goto/16 :goto_2

    .line 179
    :catch_0
    move-exception v0

    :goto_5
    nop

    .line 180
    monitor-exit v3

    return-void

    .line 158
    :goto_6
    :try_start_3
    monitor-exit v3
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    throw v0

    :catchall_0
    move-exception v0

    goto :goto_6

    .line 159
    :cond_b
    monitor-exit v3

    return-void
.end method

.method public static named(I)Ljava/lang/String;
    .registers 2

    .line 126
    if-ltz p0, :cond_0

    sget-object v0, Le/e/a/CommentNg255;->COLORS:[Ljava/lang/String;

    array-length v0, v0

    if-ge p0, v0, :cond_0

    sget-object v0, Le/e/a/CommentNg255;->COLORS:[Ljava/lang/String;

    aget-object p0, v0, p0

    goto :goto_0

    :cond_0
    const/4 p0, 0x0

    :goto_0
    return-object p0
.end method

.method private static prefs(Ljava/lang/Object;)Landroid/content/SharedPreferences;
    .registers 3

    .line 101
    instance-of v0, p0, Le/e/a/d0;

    const/4 v1, 0x0

    if-nez v0, :cond_0

    return-object v1

    .line 102
    :cond_0
    check-cast p0, Le/e/a/d0;

    .line 103
    iget-object v0, p0, Le/e/a/d0;->c:Le/e/a/g0;

    if-eqz v0, :cond_1

    iget-object v0, p0, Le/e/a/d0;->c:Le/e/a/g0;

    iget-object v1, v0, Le/e/a/g0;->h:Landroid/content/SharedPreferences;

    .line 104
    :cond_1
    if-nez v1, :cond_2

    iget-object v0, p0, Le/e/a/d0;->K:Landroid/content/Context;

    if-eqz v0, :cond_2

    iget-object p0, p0, Le/e/a/d0;->K:Landroid/content/Context;

    invoke-static {p0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v1

    :cond_2
    return-object v1
.end method

.method private static prune(Le/e/a/NicolivePlayerFrame;Le/e/a/NicoliveNg;)V
    .registers 5

    .line 94
    if-eqz p0, :cond_3

    iget-object v0, p0, Le/e/a/NicolivePlayerFrame;->comments:Le/e/a/NicoliveCommentsView;

    if-eqz v0, :cond_3

    .line 95
    nop

    .line 96
    iget-object v0, p0, Le/e/a/NicolivePlayerFrame;->comments:Le/e/a/NicoliveCommentsView;

    iget-object v0, v0, Le/e/a/NicoliveCommentsView;->items:Ljava/util/ArrayList;

    invoke-virtual {v0}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    move-result-object v0

    const/4 v1, 0x0

    :cond_0
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-nez v2, :cond_2

    .line 98
    if-eqz v1, :cond_1

    iget-object p0, p0, Le/e/a/NicolivePlayerFrame;->comments:Le/e/a/NicoliveCommentsView;

    invoke-virtual {p0}, Le/e/a/NicoliveCommentsView;->invalidate()V

    .line 99
    :cond_1
    return-void

    .line 97
    :cond_2
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Le/e/a/NicoliveCommentsView$Item;

    iget-object v2, v2, Le/e/a/NicoliveCommentsView$Item;->chat:Le/e/a/NicoliveData$Chat;

    invoke-virtual {p1, v2}, Le/e/a/NicoliveNg;->blocked(Le/e/a/NicoliveData$Chat;)Z

    move-result v2

    if-eqz v2, :cond_0

    invoke-interface {v0}, Ljava/util/Iterator;->remove()V

    const/4 v1, 0x1

    goto :goto_0

    .line 94
    :cond_3
    return-void
.end method

.method private static declared-synchronized refilter(Ljava/lang/Object;Le/e/a/CommentNg255$Batch;)Le/e/a/CommentNg255$Batch;
    .registers 6

    const-class v0, Le/e/a/CommentNg255;

    monitor-enter v0

    .line 109
    :try_start_0
    sget-object v1, Le/e/a/CommentNg255;->batches:Ljava/util/WeakHashMap;

    invoke-virtual {v1, p0}, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    const/4 v2, 0x0

    if-eq v1, p1, :cond_0

    monitor-exit v0

    return-object v2

    .line 110
    :cond_0
    :try_start_1
    invoke-static {p0}, Le/e/a/CommentNg255;->prefs(Ljava/lang/Object;)Landroid/content/SharedPreferences;

    move-result-object v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 111
    if-nez v1, :cond_1

    monitor-exit v0

    return-object v2

    .line 112
    :cond_1
    :try_start_2
    invoke-static {v1}, Le/e/a/CommentNg255;->current(Landroid/content/SharedPreferences;)Le/e/a/CommentNg255$Rules;

    move-result-object v1

    iget-object v3, p1, Le/e/a/CommentNg255$Batch;->raw:Ljava/util/ArrayList;

    invoke-virtual {v1, v3}, Le/e/a/CommentNg255$Rules;->visible(Ljava/util/ArrayList;)Ljava/util/ArrayList;

    move-result-object v1

    .line 113
    iget-object v3, p1, Le/e/a/CommentNg255$Batch;->visible:Ljava/util/ArrayList;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    if-ne v1, v3, :cond_2

    monitor-exit v0

    return-object v2

    .line 114
    :cond_2
    :try_start_3
    new-instance v2, Le/e/a/CommentNg255$Batch;

    iget-object v3, p1, Le/e/a/CommentNg255$Batch;->raw:Ljava/util/ArrayList;

    iget-object p1, p1, Le/e/a/CommentNg255$Batch;->ticket:Ljava/lang/Object;

    invoke-direct {v2, v3, v1, p1}, Le/e/a/CommentNg255$Batch;-><init>(Ljava/util/ArrayList;Ljava/util/ArrayList;Ljava/lang/Object;)V

    .line 115
    sget-object p1, Le/e/a/CommentNg255;->batches:Ljava/util/WeakHashMap;

    invoke-virtual {p1, p0, v2}, Ljava/util/WeakHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 116
    monitor-exit v0

    return-object v2

    .line 108
    :goto_0
    :try_start_4
    monitor-exit v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    throw p0

    :catchall_0
    move-exception p0

    goto :goto_0
.end method

.method public static reload(Le/e/a/NicoliveNg;)V
    .registers 2

    .line 139
    iget-object v0, p0, Le/e/a/NicoliveNg;->prefs:Landroid/content/SharedPreferences;

    invoke-static {v0}, Le/e/a/CommentNg255;->current(Landroid/content/SharedPreferences;)Le/e/a/CommentNg255$Rules;

    move-result-object v0

    iput-object v0, p0, Le/e/a/NicoliveNg;->ngRules255:Le/e/a/CommentNg255$Rules;

    return-void
.end method

.method public static rgb(I)Ljava/lang/String;
    .registers 3

    .line 127
    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "#"

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const v1, 0xffffff

    and-int/2addr p0, v1

    const/high16 v1, 0x1000000

    or-int/2addr p0, v1

    invoke-static {p0}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    move-result-object p0

    const/4 v1, 0x1

    invoke-virtual {p0, v1}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method
