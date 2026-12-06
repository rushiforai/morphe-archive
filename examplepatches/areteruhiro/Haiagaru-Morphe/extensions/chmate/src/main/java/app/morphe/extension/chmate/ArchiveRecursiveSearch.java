package app.morphe.extension.chmate;

import java.io.File;
import java.util.*;

/** Expand only the search snapshot; keep the ordinary folder list unchanged. */
public final class ArchiveRecursiveSearch {
    @SuppressWarnings({"rawtypes","unchecked"})
    public static Object expand(Object source,String query,boolean searching){
        if(!searching||query==null||query.trim().isEmpty()||!(source instanceof List))return source;
        try{
            File root=(File)NativeFields.find(source.getClass(),"mFile").get(source);
            android.content.Context context=Haiagaru.applicationContextForExtension();
            if(root==null||context==null)return source;
            String base=root.getCanonicalPath();
            java.lang.reflect.Constructor<?> ctor=source.getClass().getConstructor(android.content.Context.class,File.class);
            List out=(List)ctor.newInstance(context,root);
            out.removeIf(row -> sidecar(row));
            Set<String> included=new HashSet<>();
            for(Object row:out){File file=rowFile(row);if(file!=null)included.add(file.getCanonicalPath());}
            ArrayDeque<File> pending=new ArrayDeque<>();Set<String> seen=new HashSet<>();pending.add(root);int count=0;
            while(!pending.isEmpty()&&count++<10000){
                if(Thread.currentThread().isInterrupted())return source;
                File directory=pending.remove();String path=directory.getCanonicalPath();
                if(!path.equals(base)&&!path.startsWith(base+File.separator)||!seen.add(path))continue;
                List rows=(List)ctor.newInstance(context,directory);
                rows.removeIf(row -> sidecar(row));
                if(!directory.equals(root))for(Object row:rows){File file=rowFile(row);if(file!=null&&included.add(file.getCanonicalPath()))out.add(row);}
                for(Object row:rows){File file=rowFile(row);if(file!=null&&file.isDirectory()&&file.getAbsoluteFile().equals(file.getCanonicalFile()))pending.add(file);}
            }
            return out;
        }catch(Exception unavailable){android.util.Log.w("Haiagaru","Archive recursive search unavailable",unavailable);return source;}
    }
    private static boolean sidecar(Object row){
        try{File f=rowFile(row);if(f==null||f.isDirectory())return false;
            String name=f.getName().toLowerCase(java.util.Locale.ROOT);return name.endsWith(".idx")||name.endsWith(".dat")&&f.getParentFile()!=null&&f.getParentFile().getName().matches("[0-9]{9,10}");
        }catch(Exception ignored){return false;}
    }
    private static File rowFile(Object row)throws ReflectiveOperationException {
        for(java.lang.reflect.Field field:NativeFields.all(row.getClass()))if(field.getType()==File.class){field.setAccessible(true);File file=(File)field.get(row);if(file!=null)return file;}
        return null;
    }
    private ArchiveRecursiveSearch(){}
}
