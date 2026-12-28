# Replace body of:
# .method public static l(Landroid/content/Context;)Z
# in com/tappyhappy/puzzleforchildren/k.smali
#
# Original reads SharedPreferences key "purchase".
# Patched body always returns true → all packs unlocked.

.method public static l(Landroid/content/Context;)Z
    .locals 1

    const/4 v0, 0x1

    return v0
.end method
