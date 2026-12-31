"""Targeted regression contract for the shared UI and ordinary saved-tab wiring.
This verifies emitted instructions and layout arithmetic; not a device/render test.
"""
from pathlib import Path
import re,hashlib
def check(ok,message):
    if not ok:raise AssertionError(message)
def method(s,name):
    m=re.search(r'(?ms)^\.method [^\n]*'+re.escape(name)+r'\([^\n]*\n.*?^\.end method',s)
    check(m is not None,name);return m.group()
def audit(root):
    get=lambda n:(root/'e/e/a'/(n+'.smali')).read_text()
    bind=method(get('LocalNgUi268'),'bindCommentList')
    check('->setOnClickListener(' not in bind,'stock NG tab listener must be untouched')
    check('NgWidgets269;->ngCapsule' in bind,'NG tab: actual icon and caption without replacing click')
    check('->draw(Landroid/graphics/Canvas;' in get('NgWidgets269$CapsuleIcon') and '->ascent()F' in get('NgWidgets269$CapsuleIcon') and '->descent()F' in get('NgWidgets269$CapsuleIcon'),'font-metric icon alignment')
    label='NGコンテンツを検索'.encode('unicode_escape').decode('ascii')
    field=re.search(r'(?ms)^\.method [^\n]* field\(Landroid/widget/LinearLayout;Landroid/widget/EditText;Z\)[^\n]*\n.*?^\.end method',get('NgWidgets269'))
    check(label in get('LocalNgUi268$Manager') and label in get('FilterUi269$Page') and field and 'DialogColors;->muted' in field[0] and '->setHintTextColor(I)' in field[0],'localized search and theme hint')

    check('->playerPanel(' in get('LocalNgUi268') or 'playerPanel(' in get('LocalNgUi268'),'player NG panel')
    check('->show(Landroid/preference/PreferenceActivity;)V' in method(get('FilterUi110'),'show'),'content filter manager route')
    check('FilterEditor269;->edit' in method(get('FilterEditor110'),'edit'),'content filter editor route')
    for name in ('LocalNgUi268$Manager','FilterEditor269'):
        s=get(name);check('NgWidgets269;->choice' in s and 'NgWidgets269;->field' in s and 'NgWidgets269;->showForm' in s,name+' shared editor')
    check('NgWidgets269;->tabs' in get('FilterUi269$Page'),'underlined management selection')
    manager=get('LocalNgUi268$Manager')
    check('NgWidgets269;->tabs' in manager and 'NgWidgets269;->chips' in manager,'separate tab and chip roles')
    check('NgWidgets269;->ruleRow' in get('LocalNgUi268$Manager$Rows') and 'NgWidgets269;->ruleRow' in get('FilterUi269$Page$Rows'),'same compact row binder')
    shared=get('NgWidgets269');strip=get('NgWidgets269$Strip')
    check('->setMaxLines(I)' in strip and '->setHorizontallyScrolling(Z)' in strip and '->setSingleLine(Z)' not in strip,'single scroll owner for tab labels')
    overflow=re.search(r'(?ms)^\.method [^\n]* menu\(Landroid/view/View;\[Ljava/lang/String;\[II[\w/;$]*.*?^\.end method',shared)
    check(overflow and 'UiDialogs;->glassFeedAppOverflow259' in overflow[0] and 'UiDialogs;->glassPopup24' in overflow[0] and '->getDesiredWidth' in overflow[0] and '->setCompoundDrawablesRelative' not in overflow[0] and '->getMaxAvailableHeight' in overflow[0],'measured glass menu')
    check('Le/e/a/NgWidgets269;->searchField' in manager and 'Le/e/a/NgWidgets269;->searchField' in get('CommentSearchUi268$State'),'same compact search path')
    check('Le/e/a/NgWidgets269$FieldRow;' in shared and method(get('NgWidgets269$FieldRow'),'onDraw').count('->drawRoundRect')==1,'control-owned fill survives clearing of a panel background')
    check('NgWidgets269$RuleList;-><init>' in manager and 'NgWidgets269$RuleList;-><init>' in get('FilterUi269$Page'),'shared transparent list')
    check('->setBackground(Landroid/graphics/drawable/Drawable;)' in get('NgWidgets269$RuleList'),'transparent list rejects dialog surface')
    check('->drawCircle' in method(get('NgWidgets269$FieldRow'),'onDraw'),'accent search glyph')
    check('Le/e/a/LocalNgUi268$Manager$Entry;' in manager and '->statusFilter' in manager and '->setSingleChoiceItems' not in method(manager,'more'),'direct independent status actions')
    check('NgWidgets269;->fillDialog' in method(get('LocalNgUi268'),'show') and '->getMinimumHeight' in get('NgWidgets269'),'available dialog height preserves footer')
    check('->settingsChrome' in method(get('LocalNgUi268'),'show') and '->settingsChrome' not in method(get('LocalNgUi268'),'playerPanel'),'settings-only footer placement')
    check('ExpressiveControl264;->check' in method(shared,'check') and 'Landroid/widget/CheckBox;' in method(shared,'check') and 'GestureMaterialSwitch286' not in shared,'checkbox controls')
    check('CommentFollowSwitch296;->prepare' not in get('CommentListExtras'),'preserve native follow checkbox')
    for name in ('LocalNgUi268$Manager$Rows','FilterUi269$Page$Rows'):
        check('NgWidgets269;->check' in get(name),name+' enabled control')
    for name in ('LocalNgUi268$Manager','FilterEditor269'):
        check('NgWidgets269;->validation' in get(name),name+' validation')
    longpress=method(get('LocalNgUi268$LongNg'),'onItemLongClick')
    check(all(n in longpress for n in ('->getHeaderViewsCount()', 'Le/e/a/r;->b:', 'LocalNgStore268;->fields(')) and 'getItemAtPosition' not in longpress,'underlying comment from stock adapter, not integer position')
    check('NgWidgets269;->searchFrameHeight' in get('AppBarPlacement202$Controller'),'app and editor stay in available IME frame')
    check('SearchRange;->picker' in manager and 'DatePickerDialog' not in manager,'shared search calendar for deadlines')
    check('NgWidgets269;->playerInsets' in method(get('LocalNgUi268'),'playerPanel'),'player measured inset')
    check('nicoid-video-tabs' in shared and 'MultiTabs227;->HOSTS' in shared,'real tab bar tags, not whole decor')
    check('ExpressiveMotion264;->indicator' in strip and 'ExpressiveMotion264;->fastSpatial' in shared,'shared motion roles')
    check('->setCornerRadii' in shared and '->addUpdateListener' in shared,'shape morph')
    dialogs=get('UiDialogs'); anchor=method(dialogs,'anchoredSource263')
    check(all(x in anchor for x in ('->tokenDialog260','->mayUseWindow260','->ownedPopup262','->getRotation','->glassStatic24','->plainCoords263')),'registered dialog anchor with unchanged security checks')
    check('->reportMenu263' in method(dialogs,'glassPopup24'),'nested custom popup anchor')
    check('0x7e025782' in method(dialogs,'glassPane24') and '0xff' in method(dialogs,'glassPane24'),'opaque unsafe-anchor fallback')
    check('PlaylistRecoveryUi268;->options' in method(get('LocalPlaylists'),'options') and 'PlaylistRecoveryUi268;->catalog' not in get('LocalPlaylists$Page'),'maintenance overflow only')
    check('PlaylistRepair268;->canUndo' in method(get('PlaylistRecoveryUi268'),'options'),'undo requires exact snapshot')
    book=method(get('BookmarkUi268$Pane$Cell'),'bindRow')
    check('->open:Z' in book and '->setMaxLines(I)' in book and '->setEllipsize' in book and '->rotation(F)' in book,'single expanded title/list state and chevron motion')
    check('->setLineSpacing(FF)' in book,'memo line spacing')
    check('->measureText(Ljava/lang/String;)F' in book and 'NgWidgets269;->blend' not in book,'plain measured timestamp')
    glyph=method(get('ControlChrome270'),'glyph')
    check('->getForeground()Landroid/graphics/drawable/Drawable;' in glyph and '->setForeground(Landroid/graphics/drawable/Drawable;)V' in glyph,'reuse existing foreground bounds')
    check('UiDialogs;->glassCustom257' in get('NgWidgets269'),'custom dialog glass')
    check('->setDimAmount(F)' not in get('NgWidgets269'),'nested dialog dim')
    route=get('TabRoutes228')
    check('TabChrome228;->historyTitle' in route,'retained history title correction')
    backup=get('SettingsBackupData')
    check('nicoid_local_ng_rules_268' in backup and 'FeatureBackup272;->validate' in method(backup,'decode') and 'LocalNgStore268;->validateBackup' in method(get('FeatureBackup272'),'validate'),'retain validated local NG backup')
    check('FeatureBackup272;->known' in method(backup,'decode') and 'Ljava/util/Map;->containsKey' in method(get('FeatureBackup272'),'known') and '->getJSONObject(' in method(backup,'decode'),'unknown setting keys excluded by original allowlist')
    check('Show the Shorts entry below Rankings' not in get('UiStrings') and 'Show the Niconico Live entry below Shorts' not in get('NicoliveEntry'),'old summary')
    search=get('CommentSearchUi268$State')
    check('NgWidgets269;->reveal' in method(search,'open') and 'NgWidgets269;->reveal' in method(search,'close'),'on-demand search')
    check('->setSelectionFromTop(II)V' in method(search,'close'),'scroll restoration')
    print('PASS actual DEX NG listener, shared controls, glass modal, history title, local NG backup, search restore')
def geometry():
    # This is a narrow deterministic geometry model, not a device-render test.
    # Segment and chip hit targets scroll when the labels cannot fit.
    def overlap(list_top,list_height,bar_top,bar_height,side_overlap):
        return list_top+list_height-bar_top if side_overlap and bar_height>0 and list_top<bar_top<list_top+list_height else 0
    for width in (280,320,360,411,600,840):
        for font in (1,1.15,1.3,2):
            available=width-32
            assert available>=2*48+8
            for n in (2,3,4):
                if width<400 or font>1.15 or n>3:
                    assert available>=48
                else:
                    assert (available-2*(n-1))/n>=48
    # All bar placements reduce to a measured intersection (top, below,
    # overlay, above player, hidden, non-intersecting second pane).
    for args,expected in [((100,500,550,48,True),50),((100,500,600,48,True),0),((100,500,50,48,True),0),((100,500,550,48,False),0),((100,500,550,0,True),0),((100,500,100,48,True),0)]:
        check(overlap(*args)==expected,'measured bar overlap')
    print('PASS spacing/scroll eligibility and measured-overlap model (not Android layout rendering)')
if __name__=='__main__':geometry()
