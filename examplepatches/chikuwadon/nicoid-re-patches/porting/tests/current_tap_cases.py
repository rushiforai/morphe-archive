"""Tap-control tests on real projected classes, with framework/inline-window doubles."""
import ast
import os
from pathlib import Path
import subprocess
from current_notification_cases import popup_additional_sources

OWNERS = {'TapControls141','TapRegions141','PopupTouch125','PopupTouchPolicy125'}


def fixture(shared):
    data=ast.parse((shared/'regression155.py').read_text(encoding='utf8'))
    (initial,)=(n.value for n in data.body if isinstance(n,ast.Assign)
                and isinstance(n.targets[0],ast.Name) and n.targets[0].id=='fixtures')
    fixtures=ast.literal_eval(initial)
    del fixtures['e/e/a/Bridge155Test.java']
    # Interpret only the original literal fixture declarations; do not run
    # the old compiler pipeline or copy 55 assertions into a second suite.
    edits=0
    for n in ast.parse((shared/'tap-regions-regression.py').read_text(encoding='utf8')).body:
        if isinstance(n,ast.Expr) and isinstance(n.value,ast.Call):
            call=n.value
            if isinstance(call.func,ast.Attribute) and isinstance(call.func.value,ast.Name) and call.func.value.id=='fixtures' and call.func.attr=='update':
                fixtures.update(ast.literal_eval(call.args[0])); edits+=1
        elif isinstance(n,ast.Assign) and isinstance(n.targets[0],ast.Subscript):
            left=n.targets[0];call=n.value
            if (not isinstance(left.value,ast.Name) or left.value.id!='fixtures' or not
                (isinstance(call,ast.Call) and isinstance(call.func,ast.Attribute) and call.func.attr=='replace'
                 and isinstance(call.func.value,ast.Subscript) and isinstance(call.func.value.value,ast.Name)
                 and call.func.value.value.id=='fixtures' and ast.dump(call.func.value.slice)==ast.dump(left.slice))):
                raise ValueError('review changed tap fixture assignment')
            key=ast.literal_eval(left.slice); old,new=map(ast.literal_eval,call.args)
            if old not in fixtures[key]: raise ValueError('missing fixture replacement')
            fixtures[key]=fixtures[key].replace(old,new); edits+=1
    if edits!=3 or 'e/e/a/Tap141Test.java' not in fixtures: raise ValueError('missing tap coverage')
    # The original source fixture used concrete classes for Android's two
    # interfaces. Actual DEX uses invoke-interface, so preserve its backing
    # store, listener and editor but expose the real interface descriptors.
    prefs='android/content/SharedPreferences.java'
    fixtures['android/content/TestPreferences.java']=fixtures[prefs].replace(
        'class SharedPreferences {','class TestPreferences implements SharedPreferences {').replace(
        'SharedPreferences.this','TestPreferences.this').replace('public interface OnSharedPreferenceChangeListener {',
        'public interface UnusedListener {').replace('public class Editor {','public class Editor implements SharedPreferences.Editor {')
    fixtures[prefs]='''package android.content; public interface SharedPreferences {
        boolean getBoolean(String k,boolean v);String getString(String k,String v);void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l);
        Editor edit(); interface Editor {Editor putString(String k,String v);Editor putBoolean(String k,boolean v);void apply();}
        interface OnSharedPreferenceChangeListener {void onSharedPreferenceChanged(SharedPreferences s,String key);}}'''
    prefman='android/preference/PreferenceManager.java'
    fixtures[prefman]=fixtures[prefman].replace('public static final android.content.SharedPreferences PREFS=new android.content.SharedPreferences()',
        'public static final android.content.TestPreferences PREFS=new android.content.TestPreferences()')
    fixtures['e/e/a/FloatingInertia.java']='package e.e.a; public class FloatingInertia {public static void videoPopup(Object o,android.view.View v,android.view.MotionEvent e){}}'
    fixtures['e/e/a/VideoTabInlineController248.java']='package e.e.a; public class VideoTabInlineController248 {public static boolean inlinePlayerView(android.view.View v){return false;} public static Object inlineTouchPlayer(android.app.Activity a){return null;}}'
    fixtures['com/sauzask/nicoid/NicoidPopupViewService.java']='package com.sauzask.nicoid; public class NicoidPopupViewService extends android.app.Service {public void flushDragPosition256(){}}'
    fixtures.update(popup_additional_sources())
    return fixtures


def run_cases(shared,work,projected_cp,ecj):
    src=work/'tap-src'; out=work/'tap-classes'
    files=[]
    for name,s in fixture(shared).items():
        f=src/name;f.parent.mkdir(parents=True,exist_ok=True);f.write_text(s,encoding='utf8');files.append(f)
    out.mkdir()
    subprocess.run(['java','-jar',ecj,'-8','-nowarn','-proc:none','-cp',projected_cp,'-d',out,*files],check=True)
    for cls in ('Tap141Test','PopupAdditionalCase'):
        subprocess.run(['java','-Xverify:all','-cp',os.pathsep.join((str(out),projected_cp)),'e.e.a.'+cls],check=True)


def verify_ui(source,method,ordered):
    owner='TapRegionSettings141'
    editor=owner+'$Editor'
    ordered(owner,'open','TapControls141;->settings(', 'TapRegionSettings141$Editor;-><init>(',
        '->setPositiveButton(', '->setNeutralButton(', '->create()', 'Dev112;->show(', '->roundDialog(')
    ordered(editor,'showAreas','->setCornerRadius(', 'Landroid/widget/PopupWindow;', '->setContentView(',
        '->setFocusable(', '->setOutsideTouchable(', '->setChecked(', '->showAsDropDown(')
    if '->setSingleChoiceItems(' in method(editor,'showAreas') or 'Landroid/widget/PopupMenu;' in method(editor,'showAreas'):
        raise ValueError('area picker must be an anchored rounded selector')
    ordered(editor,'lambda$showAreas$2$e-e-a-TapRegionSettings141$Editor','->select(I)V','->dismiss()V')
    if not all(x in method(editor,'<init>') for x in ('->setPadding(', '->setMargins(', '->setMinHeight(')):
        raise ValueError('missing editor spacing/touch boundary')
    regions=source('e/e/a/TapRegions141')
    for key,value in (('ALL',0),('EDGES',1),('VERTICAL_EDGES',2),('CENTER',3),('CUSTOM',4)):
        if f'.field static final {key}:I = 0x{value:x}' not in regions: raise ValueError('changed region ID: '+key)
