package dev.vtsal.blinkitlit.extension;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.AtomicFile;
import java.io.*;
import java.security.KeyStore;
import java.util.*;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import org.json.*;

/** One local, encrypted snapshot in noBackupFilesDir. Account digest is AAD only,
 * never stored. No phone number, address, product, token or raw response is cached. */
final class HistoryCache{
    private static final String ALIAS="community_insights_aes_v1";
    private static AtomicFile file(Context c){return new AtomicFile(new File(c.getNoBackupFilesDir(),"community_insights_v1.bin"));}
    private static SecretKey key(boolean create)throws Exception{
        KeyStore s=KeyStore.getInstance("AndroidKeyStore");s.load(null);
        java.security.Key k=s.getKey(ALIAS,null);
        if(k instanceof SecretKey)return (SecretKey)k;
        if(!create)return null;
        KeyGenerator g=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
        g.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256).build());
        return g.generateKey();
    }
    static final class Saved{
        final List<SpendingLedger.Row> rows;final long timestamp;final int pages,unknown,kind;
        Saved(List<SpendingLedger.Row> r,long t,int p,int u,int sourceKind){
            rows=r;timestamp=t;pages=p;unknown=u;kind=sourceKind;
        }
    }
    static synchronized Saved read(Context c,byte[] account){
        try{
            AtomicFile file=file(c);
            if(!file.getBaseFile().exists()||file.getBaseFile().length()>6*1024*1024)return null;
            SecretKey k=key(false);if(k==null)return null;
            byte[] data=file.readFully();if(data.length<29||data[0]!=1)return null;
            Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE,k,new GCMParameterSpec(128,Arrays.copyOfRange(data,1,13)));
            cipher.updateAAD(account);
            JSONObject json=new JSONObject(new String(cipher.doFinal(data,13,data.length-13),java.nio.charset.StandardCharsets.UTF_8));
            JSONArray a=json.getJSONArray("rows");if(a.length()>HistorySyncPolicy.MAX_ROWS)return null;
            SpendingLedger ledger=new SpendingLedger();List<SpendingLedger.Row> rows=new ArrayList<>();
            for(int i=0;i<a.length();i++){
                JSONArray r=a.getJSONArray(i);
                SpendingLedger.Row row=SpendingLedger.fromCache(r.getString(0),r.getString(1),"INR "+r.getString(2));
                if(row==null)return null;rows.add(row);
            }
            ledger.merge(rows);
            long at=json.getLong("at");if(at<=0||at>System.currentTimeMillis()+60000)return null;
            return new Saved(ledger.delivered(),at,json.getInt("pages"),json.getInt("unknown"),json.optInt("kind",0));
        }catch(Exception|LinkageError e){return null;}
    }
    static synchronized boolean write(Context c,byte[] account,Saved saved){
        AtomicFile file=file(c);FileOutputStream out=null;
        try{
            if(saved.rows.isEmpty()||saved.rows.size()>HistorySyncPolicy.MAX_ROWS)return false;
            JSONArray a=new JSONArray();
            for(SpendingLedger.Row r:saved.rows){JSONArray x=new JSONArray();x.put(r.id);x.put(r.dateKey());x.put(r.amount.toPlainString());a.put(x);}
            JSONObject j=new JSONObject();j.put("at",saved.timestamp);j.put("pages",saved.pages);j.put("unknown",saved.unknown);j.put("kind",saved.kind);j.put("rows",a);
            Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.ENCRYPT_MODE,key(true));cipher.updateAAD(account);
            byte[] iv=cipher.getIV();if(iv.length!=12)return false;
            byte[] encrypted=cipher.doFinal(j.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            out=file.startWrite();out.write(1);out.write(iv);out.write(encrypted);file.finishWrite(out);return true;
        }catch(Exception|LinkageError e){if(out!=null)file.failWrite(out);return false;}
    }
    static synchronized void clear(Context c){try{file(c).delete();}catch(RuntimeException ignored){}}
}
