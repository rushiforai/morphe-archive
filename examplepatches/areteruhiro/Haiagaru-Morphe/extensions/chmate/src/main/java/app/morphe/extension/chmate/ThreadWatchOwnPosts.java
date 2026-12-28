package app.morphe.extension.chmate;

import android.content.Context;
import java.io.*;
import java.util.*;

/** Read native own-post flags and apply imported marks through ChMate's index writer. */
final class ThreadWatchOwnPosts {
    static Set<Integer> read(Context context,ThreadWatchRules.Target target)throws Exception{
        return read(context, board(context,target), target.id);
    }
    static Set<Integer> read(Context context, String board, String id) throws Exception {
        if (board == null || board.contains("/") || board.contains("\\") || board.contains("..") ||
                !id.matches("[0-9]{1,18}")) return Collections.emptySet();
        File file=new File(new File(HaiagaruSyncSnapshot.externalRoot(context),"dat"),board+"_"+id+".idx");
        if(!file.isFile())return Collections.emptySet();
        if(file.length()>2*1024*1024)throw new IOException("Index too large");
        try(BufferedReader reader=new BufferedReader(new InputStreamReader(new FileInputStream(file),java.nio.charset.StandardCharsets.UTF_8))){
            reader.readLine();return ThreadWatchRules.ownPosts(reader.readLine());
        }
    }
    static void mark(Context context, ThreadWatchRules.Target target, Set<Integer> numbers) throws Exception {
        mark(context, board(context, target), target.id, numbers);
    }
    static void mark(Context context, String nativeBoard, String nativeId, Set<Integer> numbers) throws Exception {
        if (numbers.isEmpty()) return;
        Set<Integer> missing = new HashSet<>(numbers);
        missing.removeAll(read(context, nativeBoard, nativeId));
        if (missing.isEmpty()) return;
        setFlags(context,nativeBoard,nativeId,missing,1,1,true);
    }

    /** Set native response-index flags, preserving an existing explicit choice when requested. */
    static void setFlags(Context context,String nativeBoard,String nativeId,Set<Integer> numbers,
                         int mask,int value,boolean preserveExisting)throws Exception {
        if(numbers.isEmpty())return;
        String version = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        String typeName = version.contains("191") ? "o.r8lambdaY6jOWe768BsjNXDLvrbMiwug18"
                : version.contains("226") ? "o.SocketAdapter" : "o.hMq3";
        String readMethod = version.contains("191") ? "d" : version.contains("226") ? "a" : "b";
        String writeMethod = version.contains("226") ? "d" : "e";
        File directory = new File(HaiagaruSyncSnapshot.externalRoot(context), "dat");
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("Index directory unavailable");
        if (nativeBoard.contains("/") || nativeBoard.contains("\\") || nativeBoard.contains("..") ||
                !nativeId.matches("[0-9]{1,18}")) throw new IOException("Invalid native index identity");
        File dat = new File(directory, nativeBoard + "_" + nativeId + ".dat");
        Class<?> type = Class.forName(typeName, false, context.getClassLoader());
        java.lang.reflect.Method read = type.getMethod(readMethod, int.class);
        java.lang.reflect.Method write = type.getMethod(writeMethod, int[].class, int.class, int.class);
        Object index = type.getConstructor(File.class).newInstance(dat);
        try {
            for (int number : numbers) {
                if (number < 1 || number > 1_000_000) continue;
                int existing=((Number)read.invoke(index,number)).intValue()&mask;
                if(existing==value||preserveExisting&&existing!=0)continue;
                // Native method clears the supplied mask and ORs the supplied value under its own lock.
                write.invoke(index, new int[]{number}, mask, value);
            }
        } finally {
            for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                if (!android.os.FileObserver.class.isAssignableFrom(field.getType())) continue;
                field.setAccessible(true);
                android.os.FileObserver observer = (android.os.FileObserver) field.get(index);
                if (observer != null) observer.stopWatching();
            }
        }
    }
    static String board(Context context,ThreadWatchRules.Target target)throws Exception{
        String version=context.getPackageManager().getPackageInfo(context.getPackageName(),0).versionName;
        Class<?> type=Class.forName("jp.syoboi.a2chMate.client.BBSUrlInfo",false,context.getClassLoader());
        Object info=type.getMethod(version.contains("191")||version.contains("226")?"c":"d",String.class).invoke(null,target.url);
        if(info==null)throw new IOException("Thread unavailable");
        String board=RefreshTargets.nativeBoard(info,version).toString();
        if(board.contains("/")||board.contains("\\")||board.contains(".."))throw new IOException("Invalid native board identity");
        return board;
    }
    private ThreadWatchOwnPosts(){}
}
