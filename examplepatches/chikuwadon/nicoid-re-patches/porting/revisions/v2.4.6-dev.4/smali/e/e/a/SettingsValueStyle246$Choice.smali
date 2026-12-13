.class final Le/e/a/SettingsValueStyle246$Choice;
.super Ljava/lang/Object;
.source "SettingsValueStyle246.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Le/e/a/SettingsValueStyle246;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x1a
    name = "Choice"
.end annotation


# instance fields
.field final description:Ljava/lang/String;

.field final entries:[Ljava/lang/String;

.field final initial:I

.field final key:Ljava/lang/String;

.field final values:[I


# direct methods
.method constructor <init>(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;[II)V
    .registers 6

    .line 119
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 120
    iput-object p1, p0, Le/e/a/SettingsValueStyle246$Choice;->key:Ljava/lang/String;

    .line 121
    iput-object p2, p0, Le/e/a/SettingsValueStyle246$Choice;->description:Ljava/lang/String;

    .line 122
    iput-object p3, p0, Le/e/a/SettingsValueStyle246$Choice;->entries:[Ljava/lang/String;

    .line 123
    iput-object p4, p0, Le/e/a/SettingsValueStyle246$Choice;->values:[I

    .line 124
    iput p5, p0, Le/e/a/SettingsValueStyle246$Choice;->initial:I

    .line 125
    return-void
.end method


# virtual methods
.method label(I)Ljava/lang/String;
    .registers 5

    .line 128
    iget-object v0, p0, Le/e/a/SettingsValueStyle246$Choice;->values:[I

    const/4 v1, 0x0

    if-nez v0, :cond_d

    iget-object v0, p0, Le/e/a/SettingsValueStyle246$Choice;->entries:[Ljava/lang/String;

    if-eqz p1, :cond_a

    const/4 v1, 0x1

    :cond_a
    aget-object p1, v0, v1

    return-object p1

    .line 129
    :cond_d
    const/4 v0, 0x0

    :goto_e
    iget-object v2, p0, Le/e/a/SettingsValueStyle246$Choice;->values:[I

    array-length v2, v2

    if-lt v0, v2, :cond_18

    .line 130
    iget-object p1, p0, Le/e/a/SettingsValueStyle246$Choice;->entries:[Ljava/lang/String;

    aget-object p1, p1, v1

    return-object p1

    .line 129
    :cond_18
    iget-object v2, p0, Le/e/a/SettingsValueStyle246$Choice;->values:[I

    aget v2, v2, v0

    if-ne p1, v2, :cond_23

    iget-object p1, p0, Le/e/a/SettingsValueStyle246$Choice;->entries:[Ljava/lang/String;

    aget-object p1, p1, v0

    return-object p1

    :cond_23
    add-int/lit8 v0, v0, 0x1

    goto :goto_e
.end method
