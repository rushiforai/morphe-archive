#!/usr/bin/env python3
"""Run the store for a picked font file on the JVM: what counts as a font, which fonts are only for symbols, the size
limit, and that a file that is no font leaves the one kept before."""
import base64
from pathlib import Path
import sys

sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parent))
from host_java import PACKAGE, run
from tiny_font import font

EXTRA = {
    'android/content/Context.java': '''package android.content; public class Context {
        public static java.io.File files; public java.io.File getFilesDir(){return files;}
        public android.content.res.Resources getResources(){return null;}}''',
    PACKAGE + 'Logger.java': '''package io.github.jordanwoodson.extension.shared; public class Logger {
        public static void w(String s){}}''',
}
FONTS = {f'{kind}{form}': font(text, form=form) for form in (0, 4, 6) for kind, text in (('text', 'AB1'), ('symbols', '19'))}
FONTS |= {'text12': font('A1\U0001F600', form=12), 'symbols12': font('1\U0001F600', form=12), 'symbols4b': font('9Z')}

PROBE = r'''
import io.github.jordanwoodson.extension.shared.FontFile;
import android.content.Context;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class FontFileProbe {
  static final Context CONTEXT=new Context();
  static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
  static boolean save(byte[] font)throws Exception{return FontFile.save(CONTEXT,"chat_font",new ByteArrayInputStream(font));}
  static String kept(){return FontFile.kept(CONTEXT,"chat_font");}
  public static void main(String[] args)throws Exception{
    Context.files=Files.createTempDirectory("lurk-font").toFile();
    check(kept()==null&&FontFile.read(CONTEXT,"chat_font")==null,"a font before one was picked");
    byte[] last=null;
    for(String line:FONTS.split("\n")){
      String[] parts=line.split(" ");last=Base64.getDecoder().decode(parts[1]);
      check(save(last),parts[0]+" not taken");
      check(parts[0].startsWith(kept()),parts[0]+" kept as "+kept());
      check(Arrays.equals(last,FontFile.read(CONTEXT,"chat_font")),parts[0]+" changed");
      check(new File(Context.files,"lurk").list().length==1,parts[0]+": more than one file kept");
    }
    String kind=kept();
    byte[] text="Just a text file, long enough to look into.".getBytes();
    check(!save(text)&&!save(new byte[0])&&!save(new byte[]{0,1,0,0}),"no font, but taken");
    check(!save("ttcf and more bytes after it".getBytes()),"a collection, which a page can't load, taken");
    check(!save(new byte[FontFile.MAX_BYTES+1]),"a file over the limit taken");
    Random random=new Random(162);
    for(int i=0;i<last.length;i+=3)save(Arrays.copyOf(last,i));
    for(int i=0;i<3000;i++){byte[] broken=last.clone();for(int j=0;j<6;j++)broken[random.nextInt(broken.length)]=(byte)random.nextInt();save(broken);}
    check(save(last)&&!save(text)&&kind.equals(kept())&&Arrays.equals(last,FontFile.read(CONTEXT,"chat_font")),"a file that is no font replaced the one kept");
    check(save("wOF2 and compressed bytes".getBytes())&&"text".equals(kept()),"a web font not taken");
    FontFile.delete(CONTEXT,"chat_font");
    check(kept()==null&&new File(Context.files,"lurk").list().length==0,"files left after deleting");
    System.out.println("PASS font file");
  }
}
'''
lines = '\\n'.join(f'{name} {base64.b64encode(data).decode()}' for name, data in FONTS.items())
PROBE = PROBE.replace('static final Context CONTEXT', f'static final String FONTS="{lines}";\n  static final Context CONTEXT', 1)

if __name__ == '__main__':
    run('FontFileProbe', ['FontFile.java'], PROBE, [''], extra=EXTRA)
