package dev.rikunode.futatabi.picker;

import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.util.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;

/** Private sheet returning the stock FilePicker URI result, not an upload. */
public final class AttachmentPickerActivity extends Activity {
    private static final String ORIGINAL="original";
    private static final int PERMISSION=1, FILE=2;
    private static final String[] TYPES={"image/jpeg","image/png","image/webp","image/gif"};
    private static final Set<String> ALLOWED=new HashSet<>(Arrays.asList(
        "image/jpeg","image/png","image/webp","image/gif","video/mp4","video/webm"));
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final ThreadPoolExecutor thumbs=new ThreadPoolExecutor(2,2,0,TimeUnit.MILLISECONDS,
        new LinkedBlockingQueue<Runnable>());
    private final CancellationSignal cancel=new CancellationSignal();
    private final LruCache<Uri,Bitmap> cache=new LruCache<Uri,Bitmap>(8*1024*1024){
        @Override protected int sizeOf(Uri k,Bitmap b){return b.getByteCount();}
    };
    private Intent original;
    private boolean browsing,requested,loading,dark;
    private GridView grid;
    private TextView empty;
    private Button photos,collections;
    private List<Item> all=Collections.emptyList(),albums=Collections.emptyList();
    private boolean showAlbums;
    private String bucket;

    public static boolean eligible(String action,String type,boolean multiple,String[] filters){
        if(!Intent.ACTION_OPEN_DOCUMENT.equals(action)||!"*/*".equals(type))return false;
        // Futatter 3.1.1 Kakikomi apuko uses any + allowMultiple.
        // Backup import uses any + single; preserve its original picker.
        if(filters==null||filters.length==0)return multiple;
        if(multiple)return false;
        boolean image=false,video=false;
        for(String t:filters){
            if(!ALLOWED.contains(t))return false;
            image|=t.startsWith("image/");video|=t.startsWith("video/");
        }
        return image&&video;
    }
    public static void launch(Activity a,Intent intent,int request){
        if(Build.VERSION.SDK_INT>=29 && eligible(intent.getAction(),intent.getType(),
                intent.getBooleanExtra(Intent.EXTRA_ALLOW_MULTIPLE,false),
                intent.getStringArrayExtra(Intent.EXTRA_MIME_TYPES))){
            try{
                a.startActivityForResult(new Intent(a,AttachmentPickerActivity.class)
                    .putExtra(ORIGINAL,intent),request);
                return;
            }catch(ActivityNotFoundException|SecurityException ignored){}
        }
        a.startActivityForResult(intent,request);
    }
    private boolean granted(String p){return checkSelfPermission(p)==PackageManager.PERMISSION_GRANTED;}
    private boolean canRead(){
        return Build.VERSION.SDK_INT>=33
            ? granted(Manifest.permission.READ_MEDIA_IMAGES) ||
              (Build.VERSION.SDK_INT>=34 && granted("android.permission.READ_MEDIA_VISUAL_USER_SELECTED"))
            : granted(Manifest.permission.READ_EXTERNAL_STORAGE);
    }
    @Override public void onCreate(Bundle state){
        dark=(getResources().getConfiguration().uiMode&0x30)==0x20;
        try{long m=getSharedPreferences("FlutterSharedPreferences",0).getLong("flutter.themeMode",1L);
            if(m==0||m==1)dark=m==1;}catch(RuntimeException ignored){}
        if(dark)setTheme(android.R.style.Theme_Material_Dialog_NoActionBar);
        super.onCreate(state);
        original=getIntent().getParcelableExtra(ORIGINAL);
        if(original==null||!eligible(original.getAction(),original.getType(),
                original.getBooleanExtra(Intent.EXTRA_ALLOW_MULTIPLE,false),
                original.getStringArrayExtra(Intent.EXTRA_MIME_TYPES))){finish();return;}
        browsing=state!=null&&state.getBoolean("browsing");
        requested=state!=null&&state.getBoolean("requested");
        if(browsing)return;
        Window w=getWindow();w.setBackgroundDrawable(new ColorDrawable(dark?0xff202124:Color.WHITE));
        w.setGravity(Gravity.BOTTOM);w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        w.setDimAmount(.45f);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12),dp(8),dp(12),dp(8));
        LinearLayout tabs=new LinearLayout(this);
        photos=button("写真");collections=button("コレクション");
        tabs.addView(photos,new LinearLayout.LayoutParams(0,dp(48),1));
        tabs.addView(collections,new LinearLayout.LayoutParams(0,dp(48),1));
        root.addView(tabs);photos.setOnClickListener(v->{showAlbums=false;bucket=null;render();});
        collections.setOnClickListener(v->{showAlbums=true;bucket=null;render();});
        FrameLayout body=new FrameLayout(this);
        grid=new GridView(this);grid.setNumColumns(3);grid.setHorizontalSpacing(dp(4));
        grid.setVerticalSpacing(dp(4));grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        body.addView(grid,new FrameLayout.LayoutParams(-1,-1));
        empty=new TextView(this);empty.setTextColor(dark?Color.WHITE:Color.BLACK);
        empty.setGravity(Gravity.CENTER);body.addView(empty,new FrameLayout.LayoutParams(-1,-1));
        grid.setEmptyView(empty);root.addView(body,new LinearLayout.LayoutParams(-1,0,1));
        Button files=button("動画・ファイルから選択");
        files.setOnClickListener(v->browse());root.addView(files);
        setContentView(root);w.setLayout(-1,(int)(getResources().getDisplayMetrics().heightPixels*.82));
        render();
        if(canRead())load();
        else if(!requested){
            requested=true;
            requestPermissions(Build.VERSION.SDK_INT>=34
                ?new String[]{Manifest.permission.READ_MEDIA_IMAGES,"android.permission.READ_MEDIA_VISUAL_USER_SELECTED"}
                :new String[]{Build.VERSION.SDK_INT>=33?Manifest.permission.READ_MEDIA_IMAGES:Manifest.permission.READ_EXTERNAL_STORAGE},PERMISSION);
        }
    }
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private Button button(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);return b;}
    @Override public void onRequestPermissionsResult(int code,String[] p,int[] r){
        super.onRequestPermissionsResult(code,p,r);if(code==PERMISSION){if(canRead())load();else browse();}
    }
    private void browse(){
        if(browsing||isFinishing()||isDestroyed())return;
        browsing=true;
        try{startActivityForResult(original,FILE);}
        catch(ActivityNotFoundException|SecurityException e){setResult(RESULT_CANCELED);finish();}
    }
    @Override protected void onActivityResult(int code,int result,Intent data){
        super.onActivityResult(code,result,data);
        if(code==FILE){setResult(result,data);finish();}
    }
    @Override protected void onSaveInstanceState(Bundle out){
        out.putBoolean("browsing",browsing);out.putBoolean("requested",requested);super.onSaveInstanceState(out);
    }
    private static final class Item{
        final Uri uri;final String bucket,name;final boolean album;
        Item(Uri u,String b,String n,boolean a){uri=u;bucket=b;name=n;album=a;}
    }
    private void load(){
        if(loading||browsing)return;loading=true;
        empty.setText("読み込み中…");
        worker.execute(()->{
            List<Item> list=new ArrayList<>();Map<String,Item> groups=new LinkedHashMap<>();
            String[] filters=original.getStringArrayExtra(Intent.EXTRA_MIME_TYPES);
            Set<String> allowed=new LinkedHashSet<>(Arrays.asList(filters==null||filters.length==0?TYPES:filters));
            allowed.retainAll(Arrays.asList(TYPES));String[] args=allowed.toArray(new String[0]);
            String marks=String.join(",",Collections.nCopies(args.length,"?"));
            try(Cursor c=getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    new String[]{"_id","bucket_id","bucket_display_name","volume_name"},
                    "mime_type IN ("+marks+")",args,"date_added DESC, _id DESC",cancel)){
                if(c==null)throw new IllegalStateException("media query unavailable");
                while(c.moveToNext()){
                    if(cancel.isCanceled())return;
                    String volume=c.getString(3);if(volume==null)continue;
                    Uri u=ContentUris.withAppendedId(MediaStore.Images.Media.getContentUri(volume),c.getLong(0));
                    String key=volume+":"+c.getString(1),name=c.getString(2);
                    list.add(new Item(u,key,"",false));
                    if(!groups.containsKey(key))groups.put(key,new Item(u,key,name==null?"写真":name,true));
                }
                runOnUiThread(()->{if(!isDestroyed()&&!isFinishing()){all=list;albums=new ArrayList<>(groups.values());loading=false;render();}});
            }catch(RuntimeException e){runOnUiThread(()->{if(!isDestroyed())browse();});}
        });
    }
    private void render(){
        if(grid==null)return;
        List<Item> visible;
        if(showAlbums&&bucket==null)visible=albums;
        else if(bucket==null)visible=all;
        else{visible=new ArrayList<>();for(Item i:all)if(bucket.equals(i.bucket))visible.add(i);}
        photos.setSelected(!showAlbums);collections.setSelected(showAlbums);
        photos.setAlpha(showAlbums?.65f:1f);collections.setAlpha(showAlbums?1f:.65f);
        empty.setText(loading?"読み込み中…":"選択できる写真がありません");
        thumbs.getQueue().clear();
        grid.setAdapter(new Tiles(visible));
        grid.setOnItemClickListener((a,v,pos,id)->{
            Item i=visible.get(pos);
            if(i.album){bucket=i.bucket;render();return;}
            if(!canRead()){browse();return;}
            setResult(RESULT_OK,new Intent().setData(i.uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
            finish();
        });
    }
    private final class Tiles extends BaseAdapter{
        private final List<Item> items;
        Tiles(List<Item> items){this.items=items;}
        @Override public int getCount(){return items.size();}
        @Override public Object getItem(int p){return items.get(p);}
        @Override public long getItemId(int p){return p;}
        @Override public View getView(int p,View recycled,ViewGroup parent){
            Item item=items.get(p);
            LinearLayout cell;
            ImageView img;TextView name;
            if(recycled instanceof LinearLayout){
                cell=(LinearLayout)recycled;img=(ImageView)cell.getChildAt(0);name=(TextView)cell.getChildAt(1);
                Object old=img.getTag();if(old instanceof Future<?>){((Future<?>)old).cancel(true);if(old instanceof Runnable)thumbs.remove((Runnable)old);}
            }else{
                cell=new LinearLayout(AttachmentPickerActivity.this);cell.setOrientation(LinearLayout.VERTICAL);
                img=new ImageView(AttachmentPickerActivity.this);img.setScaleType(ImageView.ScaleType.CENTER_CROP);
                cell.addView(img,new LinearLayout.LayoutParams(-1,dp(112)));
                name=new TextView(AttachmentPickerActivity.this);name.setTextColor(dark?Color.WHITE:Color.BLACK);
                name.setSingleLine();name.setEllipsize(android.text.TextUtils.TruncateAt.END);cell.addView(name);
            }
            name.setVisibility(item.album?View.VISIBLE:View.GONE);name.setText(item.name);
            cell.setContentDescription(item.album?item.name:"写真 "+(p+1));
            img.setImageDrawable(new ColorDrawable(dark?0xff383838:0xffeeeeee));
            Bitmap hit=cache.get(item.uri);
            if(hit!=null){img.setTag(null);img.setImageBitmap(hit);return cell;}
            final ImageView target=img;
            final FutureTask<Bitmap> task=new FutureTask<Bitmap>(()->{
                try{return getContentResolver().loadThumbnail(item.uri,new Size(dp(144),dp(144)),cancel);}
                catch(Exception e){return null;}
            }){
                @Override protected void done(){
                    if(isCancelled())return;
                    try{Bitmap b=get();if(b==null)return;cache.put(item.uri,b);
                        runOnUiThread(()->{if(!isDestroyed()&&target.getTag()==this)target.setImageBitmap(b);});}
                    catch(Exception ignored){}
                }
            };
            img.setTag(task);if(!thumbs.isShutdown())thumbs.execute(task);
            return cell;
        }
    }
    @Override public void onBackPressed(){
        if(showAlbums&&bucket!=null){bucket=null;render();return;}
        super.onBackPressed();
    }
    @Override protected void onDestroy(){
        cancel.cancel();worker.shutdownNow();thumbs.shutdownNow();cache.evictAll();super.onDestroy();
    }
}
