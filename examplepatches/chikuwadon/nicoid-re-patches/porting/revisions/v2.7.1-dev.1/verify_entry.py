"""Exercise packaged comment-list apply/highlight methods. Framework widgets,
list/row/fragment fields and theme color are host boundaries, not device UI."""
from pathlib import Path
import os,subprocess
from zipfile import ZipFile

FILES={
'android/view/View.java':'''package android.view; public class View {
 public View child; public View findViewById(int id){if(id!=0x7f0801b4)throw new AssertionError("row ID");return child;}}''',
'android/widget/TextView.java':'''package android.widget; public class TextView extends android.view.View {
 CharSequence text="";public CharSequence getText(){return text;} public void setText(CharSequence s){text=s;}
 public android.content.Context getContext(){return null;}}''',
'android/text/SpannableString.java':'''package android.text; public class SpannableString implements CharSequence {
 final String s;public final java.util.List<Integer> marks=new java.util.ArrayList<>();
 public SpannableString(CharSequence text){s=text.toString();} public void setSpan(Object o,int a,int b,int flags){
 if(!(o instanceof android.text.style.BackgroundColorSpan)||flags!=33||a<0||b<=a||b>s.length())throw new AssertionError("invalid span");
 marks.add(a);marks.add(b);} public int length(){return s.length();}public char charAt(int i){return s.charAt(i);}
 public CharSequence subSequence(int a,int b){return s.substring(a,b);}public String toString(){return s;}}''',
'android/graphics/Color.java':'''package android.graphics; public class Color {
 public static int argb(int a,int r,int g,int b){return (a<<24)|(r<<16)|(g<<8)|b;}
 public static int red(int i){return i>>>16&255;}public static int green(int i){return i>>>8&255;} public static int blue(int i){return i&255;}}''',
'e/e/a/CommentSearchUi268$State.java':'''package e.e.a; final class CommentSearchUi268$State {
 boolean open,replaying;String query;java.util.List raw;android.widget.TextView result=new android.widget.TextView();}''',
'e/e/a/r.java':'package e.e.a;public class r{}',
'com/sauzask/nicoid/NicoidCommentListFragment.java':'''package com.sauzask.nicoid;public class NicoidCommentListFragment{
 public java.util.ArrayList e0;public e.e.a.r g0=new e.e.a.r();}''',
'e/e/a/UiDialogs.java':'package e.e.a;final class UiDialogs{static int accent(android.content.Context c){return 0xff0076ab;}}',
'e/e/a/LocalNgStore268.java':'package e.e.a;final class LocalNgStore268{static String body(Object row){return (String)row;}}',
'e/e/a/EntryTest.java':'''package e.e.a;
import android.text.SpannableString;import android.view.View;import android.widget.TextView;
import com.sauzask.nicoid.NicoidCommentListFragment;import java.util.*;import java.lang.ref.WeakReference;
public class EntryTest{
 public static void main(String[] x)throws Exception{
  NicoidCommentListFragment f=new NicoidCommentListFragment();CommentSearchUi268$State s=new CommentSearchUi268$State();
  java.lang.reflect.Field states=CommentSearchUi268.class.getDeclaredField("STATES");states.setAccessible(true);
  ((Map)states.get(null)).put(f,new WeakReference<>(s));s.open=true;s.query="が";String body="😀ｶﾞ/ガ";
  f.e0=new ArrayList(Arrays.asList("無関係",body));CommentSearchUi268.apply(f);
  if(f.e0.size()!=1||f.e0.get(0)!=body||!"1 / 2".contentEquals(s.result.getText()))throw new AssertionError("apply/count/identity");
  View row=new View();TextView text=new TextView();row.child=text;text.setText(body);
  CommentSearchUi268.highlight(f.g0,row);CharSequence rendered=text.getText();
  if(!body.contentEquals(rendered)||!((SpannableString)rendered).marks.equals(Arrays.asList(2,4,5,6)))throw new AssertionError("bind/spans/raw");
  s.query="Ｘ";s.replaying=true;CommentSearchUi268.apply(f);
  if(!f.e0.isEmpty()||!"0 / 2".contentEquals(s.result.getText()))throw new AssertionError("no matches");
  s.query="";CommentSearchUi268.apply(f);
  if(f.e0.size()!=2||f.e0.get(1)!=body||!"2 / 2".contentEquals(s.result.getText()))throw new AssertionError("restore/identity");
  text.setText(body);CommentSearchUi268.highlight(f.g0,row);
  if(text.getText()!=body)throw new AssertionError("clear leaves raw text");
  System.out.println("PASS candidate comment list apply/count, adapter highlight/original UTF-16 spans, edit/no-match/clear");
 }}
'''}
def run_entry(candidate,cache,area,tree,cp,actual):
    from enjarify.parsedex import DexFile
    from enjarify.jvm import writeclass
    from enjarify.jvm.optimization import options
    ui='e/e/a/CommentSearchUi268'
    needed={ui:{'<clinit>','state','apply','highlight'},ui+'$0':None}
    with ZipFile(candidate) as z:blob=z.read('nicoid/helpers.mpe')
    for c in DexFile(blob).classes:
        name=c.name.decode('ascii','replace')
        if name not in needed:continue
        names=needed.pop(name);c.parseData()
        if names is not None:c.data.methods=[m for m in c.data.methods if m.id.name.decode() in names]
        p=actual/(name+'.class');p.parent.mkdir(parents=True,exist_ok=True)
        p.write_bytes(writeclass.toClassFile(c,options.NONE))
    if needed:raise RuntimeError('missing UI entry point '+str(needed))
    src=area/'ui-entry-src';out=area/'ui-entry';out.mkdir()
    for path,code in FILES.items():
        dest=src/path;dest.parent.mkdir(parents=True,exist_ok=True);dest.write_text(code)
    android=cache/'deps/api28.jar'
    subprocess.run(['java','-jar',str(cache/'deps/ecj.jar'),'-8','-nowarn','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,[actual,android])),'-d',str(out),*map(str,sorted(src.rglob('*.java')))],check=True)
    subprocess.run(['java','-Xverify:all','-cp',os.pathsep.join(map(str,[out,actual,android])),'e.e.a.EntryTest'],check=True)
