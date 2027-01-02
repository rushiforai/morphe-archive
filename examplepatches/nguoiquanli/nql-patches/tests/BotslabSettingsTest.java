// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.nqlpatches.extension.botslab;

import cv.nguoiquanli.nqlpatches.patches.botslab.BotslabResolver;
import cv.nguoiquanli.nqlpatches.patches.botslab.Botslab300;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public final class BotslabSettingsTest {
    private static void check(boolean ok) { if (!ok) throw new AssertionError(); }

    private static final Set<String> CAMERA_AND_PRIVACY=Set.of("MARKETING","DEVICE_OFFERS","LIVE_OFFER");

    private static void verify300(File file,String pattern,Map<String,String> profile) throws Exception {
        Map<String,String> plan=BotslabResolver.discover(file,new String[]{pattern},List.of(profile));
        check(plan.size()==35);
        Botslab300.extend(plan);
        Set<String> runtime=Set.of("GRAY","BLACK","VI");
        try (RandomAccessFile out=new RandomAccessFile(file,"rw")) {
            for (String key:plan.keySet())
                if (!runtime.contains(key) && !key.startsWith("TABS_")) Choices.apply(out,plan.get(key));
            for (String locale:List.of("EN","VI")) {
                if ("VI".equals(locale)) Choices.apply(out,plan.get(locale));
                for (String theme:List.of("BLACK","GRAY","ORIGINAL")) {
                    if (runtime.contains(theme)) Choices.apply(out,plan.get(theme));
                    for (int bits=0;bits<32;bits++) {
                        Set<String> off=new HashSet<>();
                        for (Choices c:Choices.ALL) {
                            if (c.id.equals("OFFERS") && (bits&1)!=0 ||
                                c.id.equals("ORDERS") && (bits&2)!=0 ||
                                c.id.equals("TERMS") && (bits&4)!=0 ||
                                c.id.equals("ABOUT") && (bits&8)!=0 ||
                                c.id.equals("MARKETING") && (bits&16)!=0) c.toggle(off,false);
                        }
                        List<String> restore=Choices.restore(plan.keySet(),off);
                        check(restore.contains("ROW_LOOP")==((bits&15)==15));
                        for (String id:restore) Choices.undo(out,plan.get(id));
                        for (int mask=0;mask<8;mask++) {
                            int bit=1;
                            for (Choices c:Choices.ALL) if (c.kind==Choices.TAB) {
                                c.toggle(off,(mask&bit)!=0);
                                bit<<=1;
                            }
                            check(Choices.tabs(plan.keySet(),off)==mask);
                            if (mask==0) continue;
                            String recipe=plan.get("TABS_"+mask);
                            Choices.apply(out,recipe);
                            Choices.undo(out,recipe);
                        }
                        Collections.reverse(restore);
                        for (String id:restore) Choices.apply(out,plan.get(id));
                    }
                    if (runtime.contains(theme)) Choices.undo(out,plan.get(theme));
                }
                if ("VI".equals(locale)) Choices.undo(out,plan.get(locale));
            }
            for (String key:Choices.restore(plan.keySet(),plan.keySet())) Choices.undo(out,plan.get(key));
            Choices.undo(out,plan.get("SETTINGS"));
        }
        check(Botslab300.matches(file));
        System.out.println("3.0.0 verified 1536 tab, offer, drawer, privacy, language and theme combinations with byte-exact rollback");
    }

    private static void verify(String path, String[] patterns, List<Map<String,String>> profiles) throws Exception {
        File file=new File(path);
        if (Botslab300.matches(file)) verify300(file,patterns[1],profiles.get(1));
        Map<String,String> found=BotslabResolver.discover(file,patterns,profiles);
        check(found.size()==(found.containsKey("ABOUT")?35:33) && found.containsKey("SETTINGS"));
        boolean compact="".equals(found.get("SUPPORT"));
        check(compact=="".equals(found.get("HOMEBASE")));
        for (Choices c:Choices.ALL) if(c.kind!=Choices.GATE && c.kind!=Choices.TAB)
            for (String id:c.keys) if (!CAMERA_AND_PRIVACY.contains(id) && !Set.of("TERMS","ABOUT").contains(id))
            check(found.containsKey(id) && (!found.get(id).isEmpty() ||
                (compact && (id.equals("SUPPORT") || id.equals("HOMEBASE")))));
        // Every builder in both original APKs must yield the previously verified edit sequence.
        boolean exact=false;
        for (Map<String,String> profile:profiles) {
            boolean same=true;
            for (String key:profile.keySet()) same &= found.containsKey(key) && found.get(key).trim().equals(profile.get(key).trim());
            exact|=same;
        }
        check(compact || exact);
        if (compact && System.getProperty("botslab.test.dir")!=null) {
            for (String name:List.of("ROW_LOOP","ORDERS","OFFERS","BANNERS"))
                Files.writeString(Paths.get(System.getProperty("botslab.test.dir"),name),found.get(name));
        }
        found.values().removeIf(String::isEmpty);
        try (RandomAccessFile image=new RandomAccessFile(file,"rw")) {
            Map<Long,Integer> originals=new HashMap<>();
            for (Map.Entry<String,String> entry:found.entrySet()) {
                if (entry.getKey().equals("SETTINGS")) continue;
                for (String line:entry.getValue().trim().split("\n")) {
                    String[] parts=line.split(" ");
                    long pc=Long.parseLong(parts[0],16);
                    image.seek(pc);
                    int before=image.readInt();
                    check(Integer.reverseBytes(before)==(int)Long.parseLong(parts[1],16));
                    originals.putIfAbsent(pc,before);
                    image.seek(pc);
                    image.writeInt(Integer.reverseBytes((int)Long.parseLong(parts[2],16)));
                }
            }
            // Turn off each feature independently. Re-enable from its own recipe
            // before testing the next one. Shared blocks belong to the group.
            Map<Long,Integer> patched=new HashMap<>();
            for (long pc:originals.keySet()) {
                image.seek(pc);
                patched.put(pc,image.readInt());
            }
            for (Choices c:Choices.ALL) for (String id:c.keys) if (found.containsKey(id)) {
                check(Choices.restore(found.keySet(),Set.of(id)).equals(List.of(id)));
                String recipe=found.get(id);
                Choices.undo(image,recipe);
                Map<Long,Integer> touched=new HashMap<>();
                for (String row:recipe.trim().split("\n")) {
                    String[] words=row.split(" ");
                    touched.put(Long.parseLong(words[0],16),Integer.reverseBytes((int)Long.parseLong(words[1],16)));
                }
                for (long pc:originals.keySet()) {
                    image.seek(pc);
                    if (touched.containsKey(pc)) {
                        check(image.readInt()==touched.get(pc));
                        image.seek(pc);
                        image.writeInt(patched.get(pc));
                    } else check(image.readInt()==patched.get(pc));
                }
            }
            for (String key:Choices.restore(found.keySet(),found.keySet())) Choices.undo(image,found.get(key));
            for (Map.Entry<Long,Integer> entry:originals.entrySet()) {
                image.seek(entry.getKey());
                check(image.readInt()==entry.getValue());
            }
            try {
                Choices.undo(image,found.get("STORE"));
                throw new AssertionError("Accepted stale image");
            } catch (IOException expected) {}
            // Change the build ID, length and every executable file offset independently of version.
            int distance=65536;
            int ph=64+2*56;
            image.seek(ph+8);
            long from=Long.reverseBytes(image.readLong());
            image.seek(ph+32);
            long bytes=Long.reverseBytes(image.readLong());
            byte[] buffer=new byte[distance];
            while (bytes>0) {
                int n=(int)Math.min(bytes,buffer.length);
                bytes-=n;
                image.seek(from+bytes); image.readFully(buffer,0,n);
                image.seek(from+bytes+distance); image.write(buffer,0,n);
            }
            image.seek(ph+8); image.writeLong(Long.reverseBytes(from+distance));
            image.seek(0x1d8); image.write(new byte[16]);
            Map<String,String> moved=BotslabResolver.discover(file,patterns,profiles);
            moved.values().removeIf(String::isEmpty);
            check(moved.keySet().equals(found.keySet()));
            for (String key:found.keySet()) {
                String[] lines=found.get(key).trim().split("\n"), actual=moved.get(key).trim().split("\n");
                check(actual.length==lines.length);
                for (int i=0;i<lines.length;i++) {
                    int pc=Integer.parseInt(lines[i].split(" ")[0],16);
                    check(actual[i].equals(Integer.toHexString(pc+(pc<from?0:distance))+lines[i].substring(lines[i].indexOf(' '))));
                }
            }
            image.seek(Integer.parseInt(moved.get("SHIELD").split(" ")[0],16));
            image.writeInt(0);
            Map<String,String> damaged=BotslabResolver.discover(file,patterns,profiles);
            check(!damaged.containsKey("SHIELD") && damaged.containsKey("STORE") && damaged.containsKey("SETTINGS"));
        }
        System.out.println("Verified UI recipes, rollback, relocated image and isolated mismatch: "+path);
    }
    public static void main(String[] args) throws Exception {
        Set<String> ids=new HashSet<>();
        for (Choices c:Choices.ALL) for (String key:c.keys) check(ids.add(key));
        Set<String> assets=Set.of("TABS_7","OFFERS","LIVE_OFFER","DEVICE_OFFERS","ORDERS","my_order");
        check(Choices.tabs(assets,Choices.load(assets,null,false,true))==0);
        check(Choices.tabs(assets,Choices.load(assets,Set.of(),false,true))==7);
        check(Choices.tabs(assets,Choices.load(assets,Set.of("CAMERA_TABS"),false,true))==0);
        Set<String> off=Choices.load(assets,Set.of("LIVE_OFFER","TAB_SD"),true,true);
        check(Choices.tabs(assets,off)==3 && Choices.tabs(Set.of(),off)==0);
        check(Choices.restore(assets,off).equals(List.of("OFFERS","LIVE_OFFER","DEVICE_OFFERS")));
        for (Choices c:Choices.ALL) if (c.id.equals("OFFERS")) c.toggle(off,true);
        check(Choices.restore(assets,off).isEmpty());
        check(Choices.load(assets,off,true,true).equals(off));
        Map<String,String> recipes=new HashMap<>();
        Botslab300.extend(recipes);
        if (System.getProperty("botslab.test.dir")!=null)
            for (String key:recipes.keySet())
                Files.writeString(Paths.get(System.getProperty("botslab.test.dir"),key),recipes.get(key));
        check(ids.size()==41 && ids.containsAll(CAMERA_AND_PRIVACY));
        ids.removeAll(CAMERA_AND_PRIVACY);
        ids.add("SINGLE_TAB"); ids.add("ROW_LOOP");
        check(!Choices.restore(ids,Set.of("STORE")).contains("SINGLE_TAB"));
        check(Choices.restore(ids,Set.of("ORDERS")).equals(List.of("ORDERS")));
        check(Choices.restore(ids,Set.of("ORDERS","OFFERS")).equals(List.of("ORDERS","OFFERS")));
        check(Choices.restore(ids,Set.of("ORDERS","OFFERS","ABOUT","TERMS")).equals(
                List.of("ORDERS","TERMS","ABOUT","OFFERS","ROW_LOOP")));
        Set<String> sidebar=Set.of("TERMS","ABOUT","ORDERS","ROW_LOOP");
        check(Choices.load(sidebar,null,false,true).equals(Set.of("TERMS","ABOUT")));
        check(Choices.load(sidebar,Set.of("ORDERS"),true,true).equals(Set.of("ORDERS","my_order","TERMS","ABOUT")));
        check(Choices.load(sidebar,Set.of("SIDEBAR_SET","ABOUT"),true,true).equals(Set.of("ABOUT")));
        check(Choices.restore(Set.of("OFFERS","ROW_LOOP"),Set.of("OFFERS")).equals(List.of("OFFERS","ROW_LOOP")));
        check(Choices.restore(Set.of("STORE","SINGLE_TAB"),Set.of("STORE")).equals(List.of("STORE","SINGLE_TAB")));
        check(Choices.restore(ids,Collections.emptySet()).isEmpty());
        check(Choices.restore(ids,Set.of("home_multi_screen_preview")).equals(List.of("home_multi_screen_preview")));
        check(Choices.restore(Set.of("STORE","SINGLE_TAB","hasAilab"),Set.of("STORE")).equals(List.of("STORE","SINGLE_TAB")));

        String text=Files.readString(Paths.get("patches/src/main/kotlin/cv/nguoiquanli/nqlpatches/patches/botslab/BotslabUi.kt"));
        List<Map<String,String>> profiles=new ArrayList<>();
        String[] patterns=new String[2];
        for (String id:new String[]{"232","300"}) {
            patterns[profiles.size()]=text.split("private val windows"+id+" = \"\"\"")[1].split("\"\"\"")[0];
            String table=text.split("private val v"+id+" = mapOf")[1].split("\n    \\)")[0];
            Matcher m=Pattern.compile("\"(\\w+)\" to \"\"\"(.*?)\"\"\"",Pattern.DOTALL).matcher(table);
            Map<String,String> profile=new LinkedHashMap<>();
            while (m.find()) profile.put(m.group(1),m.group(2).replaceAll("(?m)^ +",""));
            check(profile.size()==(id.equals("300")?23:21) && ids.containsAll(profile.keySet()));
            profiles.add(profile);
        }
        for (String path:args) {
            // The mutation tests only ever touch a disposable copy.
            Path copy=Files.createTempFile("botslab-test-", ".bin");
            try {
                Files.copy(Paths.get(path),copy,StandardCopyOption.REPLACE_EXISTING);
                verify(copy.toString(),patterns,profiles);
            } finally { Files.deleteIfExists(copy); }
        }
        System.out.println("Botslab choices OK");
    }
}
