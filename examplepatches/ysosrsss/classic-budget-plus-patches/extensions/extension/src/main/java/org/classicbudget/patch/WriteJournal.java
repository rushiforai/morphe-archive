package org.classicbudget.patch;

import android.content.Context;
import java.io.*;
import java.util.*;
import org.json.*;

/** Private, fsynced payloads survive uncertain remote acknowledgements. */
public final class WriteJournal {
    private static WriteJournal active;
    private boolean failed;
    final Context context;final File file;final JSONObject state;
    /** Names staging files; null keeps the original WebDAV naming (also used by fixtures). */
    PublishTransport transport;
    String newStaging(String path){return transport!=null?transport.stagingFor(path):WritePolicy.STAGING+"/"+UUID.randomUUID().toString().replace("-","")+".tmp";}
    public WriteJournal(Context context,String username)throws IOException {
        this.context=context;file=new File(context.getFilesDir(),"write-ledger.json");
        try {
            String profile=WritePolicy.sha((username+WritePolicy.ROOT).getBytes(WritePolicy.UTF8));
            state=file.exists()?new JSONObject(read(file)):new JSONObject();
            if(state.has("profile")&&!profile.equals(state.getString("profile")))throw new IOException("OUTBOX_PROFILE_CHANGED");
            state.put("profile",profile);if(!state.has("entries"))state.put("entries",new JSONObject());if(!state.has("quarantined"))state.put("quarantined",new JSONArray());persist();active=this;
        }catch(JSONException error){throw new IOException("OUTBOX_CORRUPT",error);}
    }
    /** Two of the largest change sets with their quotes escaped. */
    private static final int MAX_BYTES=3*WritePolicy.MAX_BYTES;
    static String read(File file)throws IOException {
        try(FileInputStream in=new FileInputStream(file);ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(out.size()+n>MAX_BYTES)throw new IOException("OUTBOX_SIZE_LIMIT");out.write(b,0,n);}return new String(out.toByteArray(),WritePolicy.UTF8);
        }
    }
    static void atomic(File file,String text)throws IOException {
        File temporary=new File(file.getPath()+".tmp");
        try(FileOutputStream out=new FileOutputStream(temporary)){out.write(text.getBytes(WritePolicy.UTF8));out.getFD().sync();}
        if(!temporary.renameTo(file))throw new IOException("PRIVATE_STATE_RENAME_FAILED");
    }
    synchronized void healthy()throws IOException {if(failed)throw new IOException("OUTBOX_PERSISTENCE_FAILED_RESTART_REQUIRED");}
    synchronized String idleProfile() throws IOException, JSONException {
        healthy();
        JSONObject entries = state.getJSONObject("entries");
        // A stored registration that only waits for the next sync to confirm it is no unfinished export.
        for (Iterator<String> i = entries.keys(); i.hasNext();) {
            JSONObject entry = entries.getJSONObject(i.next());
            if (!"device".equals(entry.optString("mode")) || !entry.optBoolean("published")) throw new IOException("TAKEOVER_PENDING_EXPORT");
        }
        return state.getString("profile");
    }
    synchronized void persist()throws IOException {
        healthy();
        try{String data=state.toString();if(data.getBytes(WritePolicy.UTF8).length>MAX_BYTES)throw new IOException("OUTBOX_SIZE_LIMIT");atomic(file,data);}
        catch(IOException error){failed=true;throw error;}
    }
    synchronized JSONObject entry(String path)throws IOException {healthy();try{return state.getJSONObject("entries").optJSONObject(path);}catch(JSONException e){throw new IOException(e);}}
    synchronized JSONObject begin(String path,String text,String mode)throws IOException {
        healthy();
        if(text.getBytes(WritePolicy.UTF8).length>WritePolicy.MAX_BYTES)throw new IOException("WRITE_PAYLOAD_SIZE_LIMIT");
        try {
            JSONObject entries=state.getJSONObject("entries"),old=entries.optJSONObject(path);
            boolean diff=mode.equals("diff");
            writing=dataFolder(path);
            if(diff)closeOlder(entries,path,text);
            JSONArray earlier=null;
            if(old!=null) {
                if(!mode.equals(old.getString("mode")))throw new IOException("PENDING_EXPORT_CHANGED");
                if(WritePolicy.equivalent(old.getString("payload"),text,diff))return old;
                // A change set that may be in storage keeps its content. A registration only tells the present state of
                // this phone: the newer one takes the place of one whose sync was cut off. The caller has compared it with
                // the file in storage, which may still hold the older one (see wroteRegistration).
                if(diff&&(old.optBoolean("published")||transport==null||transport.optional(path)!=null))throw new IOException("PENDING_EXPORT_CHANGED");
                if(!diff){earlier=old.optJSONArray("earlier");if(earlier==null)earlier=new JSONArray();earlier.put(old.getString("sha256"));while(earlier.length()>16)earlier.remove(0);}
                close(entries,path);
            }
            if(entries.length()>=32)throw new IOException("OUTBOX_ENTRY_LIMIT");
            JSONObject entry=new JSONObject();entry.put("path",path);entry.put("mode",mode);entry.put("payload",text);if(earlier!=null)entry.put("earlier",earlier);
            entry.put("sha256",WritePolicy.sha(text.getBytes(WritePolicy.UTF8)));entry.put("staging",newStaging(path));entry.put("published",false);
            entries.put(path,entry);persist();return entry;
        }catch(JSONException error){throw new IOException("OUTBOX_FAILURE",error);}
    }
    /** Data folder of the budget written last: one storage can hold several budgets and all share this journal. */
    private String writing;
    /** Both kinds of files lie two levels below it: Devices/X.ydevice and <device guid>/<knowledge>.ydiff. */
    private static String dataFolder(String path){return path.substring(0,path.lastIndexOf('/',path.lastIndexOf('/')-1)+1);}
    /**
     * Change sets left by exports that were cut off. When the user goes on entering, the next export is not the same set
     * again but a larger one: it starts at the same change of this phone and repeats everything. The older one is closed
     * then: dropped when it never reached the storage, left there when it did. The original app leaves the same on Dropbox;
     * a device that has read both skips what it already knows. A set that the new one builds on is history. Anything else
     * is not the trace of an interrupted export and stops this one before it writes.
     */
    private void closeOlder(JSONObject entries,String path,String text)throws IOException,JSONException {
        if(transport==null)return;
        JSONObject fresh=new JSONObject(text);
        String letter=path.substring(path.lastIndexOf('_')+1,path.lastIndexOf('-')),folder=dataFolder(path);
        Map<String,Integer> start=WritePolicy.knowledge(fresh.getString("startVersion")),end=WritePolicy.knowledge(fresh.getString("endVersion"));
        List<String> done=new ArrayList<String>();
        for(Iterator<String> i=entries.keys();i.hasNext();) {
            String key=i.next();JSONObject e=entries.getJSONObject(key);
            if(key.equals(path)||!key.startsWith(folder)||!"diff".equals(e.optString("mode")))continue;
            JSONObject payload=new JSONObject(e.getString("payload"));
            Map<String,Integer> from=WritePolicy.knowledge(payload.getString("startVersion")),to=WritePolicy.knowledge(payload.getString("endVersion"));
            if(!WritePolicy.dominates(start,to)) {
                if(WritePolicy.number(start,letter)!=WritePolicy.number(from,letter))throw new IOException("PENDING_DIFF_NOT_CONTINUED");
                byte[] stored=transport.optional(key);
                if(stored!=null&&!(WritePolicy.dominates(end,to)&&WritePolicy.equivalent(new String(stored,WritePolicy.UTF8),e.getString("payload"),true)))throw new IOException("PENDING_DIFF_DIFFERS_IN_STORAGE");
            }
            done.add(key);
        }
        if(done.isEmpty())return;
        for(String key:done)close(entries,key);
        persist();
    }
    /** Removes an entry and its own staging file, so that a write still on its way cannot finish any more. */
    private void close(JSONObject entries,String key)throws IOException,JSONException {
        JSONObject e=entries.getJSONObject(key);
        if(transport!=null&&!e.optBoolean("published"))try{transport.removeStaging(e);}catch(IOException later){leave(e);}
        if(!state.has("superseded"))state.put("superseded",new JSONArray());
        JSONArray log=state.getJSONArray("superseded");
        log.put(new JSONObject().put("path",key).put("sha256",e.getString("sha256")));while(log.length()>96)log.remove(0);
        entries.remove(key);
    }
    /** The storage did not answer: this staging file is removed after the next write that works. */
    private void leave(JSONObject entry)throws JSONException {
        if(!state.has("leftStaging"))state.put("leftStaging",new JSONArray());
        JSONArray left=state.getJSONArray("leftStaging");
        left.put(new JSONObject().put("staging",entry.getString("staging")).put("sha256",entry.getString("sha256")));while(left.length()>32)left.remove(0);
    }
    /** One attempt each; a file that is no longer ours stays as evidence. */
    private void removeLeft() {
        JSONArray left=state.optJSONArray("leftStaging");
        if(left==null||transport==null)return;
        state.remove("leftStaging");
        for(int i=0;i<left.length();i++)try{transport.removeStaging(left.getJSONObject(i));}
        catch(IOException|JSONException keep){DavProvider.diagnostic(keep);}
    }
    /** The file in storage is one of our registrations: the pinned one, or one that it replaced after an earlier interruption. */
    synchronized boolean wroteRegistration(JSONObject entry,byte[] stored)throws IOException,JSONException {
        String hash=WritePolicy.sha(stored);
        if(hash.equals(entry.getString("sha256")))return true;
        JSONArray earlier=entry.optJSONArray("earlier");
        for(int i=0;earlier!=null&&i<earlier.length();i++)if(hash.equals(earlier.getString(i)))return true;
        return false;
    }
    /**
     * Change sets that wait for nothing: the database counts them as sent (the tidying after the export was cut off, or the
     * budget was loaded anew with them), or it no longer has their changes (loaded anew without them).
     */
    synchronized void forgetSettled(String devicePath,String letter,int exported,int current)throws IOException {
        healthy();
        try {
            JSONObject entries=state.getJSONObject("entries");List<String> done=new ArrayList<String>();
            for(String key:diffs(devicePath)) {
                int end=WritePolicy.number(WritePolicy.knowledge(new JSONObject(entries.getJSONObject(key).getString("payload")).getString("endVersion")),letter);
                if(end<=exported||end>current)done.add(key);
            }
            if(done.isEmpty())return;
            for(String key:done)close(entries,key);
            persist();
        }catch(JSONException error){throw new IOException(error);}
    }
    /** An export of the same budget is not finished: its change set waits here. */
    synchronized boolean diffPending(String path)throws IOException {
        healthy();
        try{return !diffs(path).isEmpty();}catch(JSONException error){throw new IOException(error);}
    }
    private List<String> diffs(String path)throws JSONException {
        String folder=dataFolder(path);JSONObject entries=state.getJSONObject("entries");List<String> out=new ArrayList<String>();
        for(Iterator<String> i=entries.keys();i.hasNext();){String key=i.next();if(key.startsWith(folder)&&"diff".equals(entries.getJSONObject(key).optString("mode")))out.add(key);}
        return out;
    }
    synchronized void published(JSONObject entry)throws IOException {try{entry.put("published",true);removeLeft();persist();}catch(JSONException error){throw new IOException(error);}}
    synchronized void forget(String path)throws IOException {try{state.getJSONObject("entries").remove(path);persist();}catch(JSONException error){throw new IOException(error);}}
    synchronized JSONObject byStaging(String path)throws IOException {
        healthy();
        try{JSONObject entries=state.getJSONObject("entries");for(Iterator<String> i=entries.keys();i.hasNext();){JSONObject e=entries.getJSONObject(i.next());if(path.equals(e.getString("staging")))return e;}return null;}
        catch(JSONException error){throw new IOException(error);}
    }
    synchronized void rotateStaging(JSONObject entry,String observedHash)throws IOException {
        healthy();
        try {
            int count=entry.optInt("stagingRotations",0);if(count>=3)throw new IOException("STAGING_RECOVERY_LIMIT");
            JSONArray quarantined=state.getJSONArray("quarantined");if(quarantined.length()>=96)throw new IOException("STAGING_QUARANTINE_LIMIT");
            JSONObject record=new JSONObject();record.put("path",entry.getString("staging"));record.put("expectedSha256",entry.getString("sha256"));record.put("observedSha256",observedHash);quarantined.put(record);
            entry.put("stagingRotations",count+1);entry.put("staging",newStaging(entry.getString("path")));persist();
        }catch(JSONException error){throw new IOException("STAGING_ROTATION_STATE_INVALID",error);}
    }
    public static void onExportCommitted(Context context) {
        WriteJournal current=active;
        if(current!=null){try{current.removePublished();}catch(Exception error){DavProvider.diagnostic(error);}return;}
        try {
            File file=new File(context.getFilesDir(),"write-ledger.json");if(!file.exists())return;
            JSONObject state=new JSONObject(read(file)),entries=state.getJSONObject("entries");List<String> done=new ArrayList<String>();
            for(Iterator<String> i=entries.keys();i.hasNext();){String key=i.next();if(entries.getJSONObject(key).optBoolean("published"))done.add(key);}
            for(String key:done)entries.remove(key);atomic(file,state.toString());
        }catch(Exception error){DavProvider.diagnostic(error);}
    }
    /** Only of the budget that was exported: another one may still wait for the end of its own interrupted export. */
    private synchronized void removePublished()throws IOException {
        if(writing==null)return;
        try{JSONObject entries=state.getJSONObject("entries");List<String> done=new ArrayList<String>();
            for(Iterator<String> i=entries.keys();i.hasNext();){String key=i.next();if(key.startsWith(writing)&&entries.getJSONObject(key).optBoolean("published"))done.add(key);}
            for(String key:done)entries.remove(key);persist();
        }catch(JSONException error){throw new IOException(error);}
    }
}
