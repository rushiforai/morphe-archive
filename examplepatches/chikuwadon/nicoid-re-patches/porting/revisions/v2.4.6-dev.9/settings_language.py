"""Move the existing language preference and localize native display paths."""


def edit(method, once):
    method('SettingsCategories241', '.method private static locate(', lambda raw: once(raw,
        '    const-string v1, "floating_player_inertia"', '''    const-string v1, "app_lang"
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-eqz v1, :other_preference
    const/4 v1, 0x0
    const/16 v2, 0x3e7
    filled-new-array {v1, v2}, [I
    move-result-object v1
    return-object v1

    :other_preference
    const-string v1, "floating_player_inertia"'''))
    method('SettingsCategories241', '.method private static isRedundantSleep(', lambda raw: once(raw,
        '    if-nez v0, :cond_1d', '''    if-nez v0, :cond_1d
    const-string v0, "player_lang"
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :check_sleep_title
    const/4 v0, 0x1
    return v0

    :check_sleep_title'''))
    method('SettingsCategories241', '.method public static apply(', lambda raw: once(once(raw,
        'Removed redundant sleep-playback preference from settings',
        'Removed retired preference from settings'),
        '    if-nez v5, :cond_bc\n',
        '''    if-nez v5, :cond_bc
    invoke-static {v2}, Le/e/a/SettingsValueStyle246;->removeEmptyLanguageCategory(Landroid/preference/PreferenceGroup;)V
'''))
    method('SettingsLabels252', '.method public static refresh(', lambda raw: once(raw,
        r'    const-string v1, "\u30a2\u30d7\u30ea\u5168\u4f53\u306e\u8a00\u8a9e"',
        r'    const-string/jumbo v1, "\u8a00\u8a9e"'))
    # The exporter must recognize preferences independently of their presence in the UI.
    method('SettingsBackup', '.method static known(', lambda raw: once(raw,
        '    const-string v6, "string"\n', '''    const-string v6, "string"
    const-string v7, "app_lang"
    invoke-interface {v0, v7, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v7, "player_lang"
    invoke-interface {v0, v7, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
'''))
    # RowDates194 already translates the prefix immediately before formatting.
    method('UiStrings', '.method static constructor <clinit>', lambda raw: once(raw,
        '    const-string v1, "Watch history"', r'''    const-string v1, "Posted"
    const-string/jumbo v3, "\u6295\u7a3f"
    filled-new-array {v1, v3}, [Ljava/lang/String;
    move-result-object v1
    const-string/jumbo v3, "\u6295\u7a3f"
    invoke-interface {v0, v3, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Watched"
    const-string/jumbo v3, "\u89c0\u770b"
    filled-new-array {v1, v3}, [Ljava/lang/String;
    move-result-object v1
    const-string/jumbo v3, "\u8996\u8074"
    invoke-interface {v0, v3, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "Watch history"'''))
    method('TabRoutes228', '.method static switchPage(', lambda raw: once(once(raw,
        '    iget-object v3, p1, Le/e/a/SavedTabs227$Tab;->label:Ljava/lang/String;',
        '    move-object v3, v5'),
        '    invoke-virtual {v0, v1}, Landroid/app/Activity;->setTitle(Ljava/lang/CharSequence;)V',
        '''    iget v3, p1, Le/e/a/SavedTabs227$Tab;->type:I
    const/16 v4, 0x8
    if-ne v3, v4, :set_page_title
    invoke-static {v1}, Le/e/a/UiStrings;->translate(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v1

    :set_page_title
    move-object v5, v1
    invoke-virtual {v0, v1}, Landroid/app/Activity;->setTitle(Ljava/lang/CharSequence;)V'''))
