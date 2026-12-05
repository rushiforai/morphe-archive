package dev.rikunode.futatabi.imageng;

import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public final class ImageNgMemoGate {
    static int checks;
    static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);checks++;}
    static JSONObject row(Path p,int i)throws Exception{
        return new JSONObject(new String(Files.readAllBytes(p),StandardCharsets.UTF_8)).getJSONArray("rules").getJSONObject(i);
    }
    public static void main(String[] args)throws Exception{
        Path dir=Paths.get(args[0]);Files.createDirectory(dir);
        Path saved=dir.resolve("futatabi-image-ng.json");
        try{
            ImageNgFeatures f=new ImageNgFeatures(String.join("",Collections.nCopies(64,"a")),null,null,1,ImageNgFeatures.Kind.THUMBNAIL);
            ImageNgStore store=new ImageNgStore(dir.toFile());
            ImageNgStore.Rule one=store.add(f,ImageNgStore.Mode.EXACT,"img","fixture");
            ImageNgStore.Rule two=store.add(f,ImageNgStore.Mode.SIMILAR,"all","");
            check(store.setEnabled(two.id,false),"disabled fixture");
            JSONObject original=row(saved,0);check(original.getString("memo").equals("fixture"),"registration memo persisted");
            JSONObject root=new JSONObject(new String(Files.readAllBytes(saved),StandardCharsets.UTF_8));
            root.getJSONArray("rules").getJSONObject(0).remove("memo");
            root.getJSONArray("rules").getJSONObject(1).put("memo",JSONObject.NULL);
            Files.write(saved,root.toString().getBytes(StandardCharsets.UTF_8));
            store=new ImageNgStore(dir.toFile());
            check(store.list().size()==2&&store.list().get(0).memo.isEmpty()&&store.list().get(1).memo.isEmpty(),"missing and null memo accepted");
            check(store.setMemo(one.id,"updated"),"edit legacy memo");
            JSONObject edited=row(saved,0);
            check(edited.getString("memo").equals("updated"),"edit persisted");
            edited.remove("memo");original.remove("memo");
            check(edited.toString().equals(original.toString()),"all other fields preserved");
            check(store.matchingRuleIds("img",f).equals(Collections.singletonList(one.id)),"matching unchanged");
            check(store.setMemo(two.id,"disabled memo"),"edit disabled");
            store=new ImageNgStore(dir.toFile());
            check(store.list().get(0).memo.equals("updated")&&store.list().get(1).memo.equals("disabled memo"),"reopen edited memos");
            check(!store.list().get(1).enabled,"disabled state preserved");
            check(store.setMemo(one.id,"")&&new ImageNgStore(dir.toFile()).list().get(0).memo.isEmpty(),"clear memo");
            byte[] before=Files.readAllBytes(saved);
            boolean rejected=false;try{store.setMemo(one.id,String.join("",Collections.nCopies(257,"a")));}catch(IllegalArgumentException e){rejected=true;}
            check(rejected&&Arrays.equals(before,Files.readAllBytes(saved)),"limit rejects without write");
            check(!store.setMemo("missing","x")&&Arrays.equals(before,Files.readAllBytes(saved)),"missing ID no write");
            check(store.setMemo(two.id,"disabled memo")&&Arrays.equals(before,Files.readAllBytes(saved)),"unchanged no write");
            try(java.util.stream.Stream<Path> paths=Files.list(dir)){check(paths.count()==1,"feature-only store file");}
            System.out.println("MEMO_PASS "+checks+" assertions");
        }finally{Files.deleteIfExists(saved);Files.deleteIfExists(dir);}
    }
}
