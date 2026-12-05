package dev.rikunode.futatabi.imageng;

import android.app.Activity;
import android.view.ViewGroup;
import android.widget.*;
import java.text.DateFormat;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Native rule UI; accepts features, never image data, paths or URLs. */
public final class ImageNgDialogs {
    private static final ExecutorService IO=Executors.newSingleThreadExecutor();
    private static final Set<String> BOARDS=new HashSet<>(Arrays.asList("img","may","jun","aimoge","animanch","mebuki"));
    private ImageNgDialogs(){}
    private interface Job<T>{T run()throws Exception;}
    private interface Result<T>{void accept(T result);}
    private static boolean active(Activity a){return !a.isFinishing()&&!a.isDestroyed();}
    private static <T> void run(Activity a,Job<T> job,Result<T> onSuccess,Runnable onFailure){
        IO.execute(()->{
            try{
                T result=job.run();
                a.runOnUiThread(()->{if(active(a))onSuccess.accept(result);});
            }catch(Exception e){
                a.runOnUiThread(()->{
                    if(active(a)){
                        Toast.makeText(a,"画像NGの処理に失敗しました。",Toast.LENGTH_LONG).show();
                        if(onFailure!=null)onFailure.run();
                    }
                });
            }
        });
    }
    private static TextView label(ImageNgStyle style,LinearLayout root,String text){
        TextView v=style.label(text,14,style.secondary,false);
        v.setPadding(0,style.dp(6),0,style.dp(6));root.addView(v);return v;
    }
    private static RadioButton radio(ImageNgStyle style,RadioGroup group,int id,String text){
        RadioButton button=new RadioButton(style.a);button.setId(id);button.setText(text);
        style.radio(button);group.addView(button);return button;
    }
    private static String boardName(String board){
        switch(board){
            case "aimoge":return "あいもげ";
            case "animanch":return "あにまん";
            case "mebuki":return "めぶきちゃんねる";
            case "all":return "全板";
            default:return board;
        }
    }
    static int previewMatches(ImageNgFeatures selected,List<ImageNgFeatures> catalog,boolean similar){
        int n=0;
        for(ImageNgFeatures candidate:catalog)if(selected.matches(candidate,similar))n++;
        return n;
    }
    /** Resolve the exact selected thumbnail on the existing IO worker.
     * A missing cache entry never substitutes a different image or writes a rule.
     */
    public static void showCachedRegistration(Activity a, ImageNgCatalogIndex.Key key,
            ImageNgCatalogIndex index, Runnable onChanged) {
        if (!active(a)) return;
        if (key == null || index == null) {
            Toast.makeText(a, "画像の特徴量を取得できませんでした。", Toast.LENGTH_LONG).show();
            return;
        }
        run(a, () -> ImageNgCacheLookup.extract(a.getApplicationContext(), key), selected ->
            showRegistration(a, key.board, selected, index.candidates(key.board, key.variant), onChanged), null);
    }
    /** Catalog candidates must be features for the current board only. */
    public static void showRegistration(Activity a,String board,ImageNgFeatures selected,
            List<ImageNgFeatures> catalog,Runnable onChanged){
        if(!active(a))return;
        if(!BOARDS.contains(board)||selected==null){
            Toast.makeText(a,"画像の特徴量を取得できませんでした。",Toast.LENGTH_LONG).show();return;
        }
        final List<ImageNgFeatures> snapshot=catalog==null?Collections.emptyList():
            new ArrayList<>(catalog.subList(0,Math.min(catalog.size(),2048)));
        ImageNgStyle style=new ImageNgStyle(a);
        LinearLayout root=style.column();
        label(style,root,"画像ファイル・画像URLはNGデータに保存しません。");
        label(style,root,"判定方法");
        RadioGroup mode=new RadioGroup(a);
        radio(style,mode,1,"完全一致のみ");
        RadioButton similar=radio(style,mode,2,"同じ画像・類似画像");
        similar.setEnabled(selected.phash!=null);
        mode.check(selected.phash==null?1:2);
        root.addView(mode);
        if(selected.phash==null)label(style,root,"単調な画像のため、完全一致のみ登録できます。");
        label(style,root,"適用範囲");
        RadioGroup scope=new RadioGroup(a);
        radio(style,scope,3,"この板のみ（"+boardName(board)+"）");radio(style,scope,4,"全板");
        scope.check(3);root.addView(scope);
        EditText memo=style.memo("");root.addView(memo);
        TextView preview=label(style,root,"");
        Runnable update=()->preview.setText(snapshot.isEmpty()?
            "現在のカタログの照合結果は未取得です。":
            "計算済み候補 "+snapshot.size()+" 件中 "+previewMatches(selected,snapshot,mode.getCheckedRadioButtonId()==2)+" 件一致（未判定画像を除く）");
        mode.setOnCheckedChangeListener((g,id)->update.run());update.run();
        ImageNgStyle.Modal modal=style.new Modal("画像NG登録",style.scroll(root),"キャンセル","登録");
        modal.positive.setOnClickListener(v->{
            final ImageNgStore.Mode m=mode.getCheckedRadioButtonId()==2?ImageNgStore.Mode.SIMILAR:ImageNgStore.Mode.EXACT;
            final String target=scope.getCheckedRadioButtonId()==4?"all":board;
            final String comment=memo.getText().toString();
            modal.busy(true);
            run(a,()->ImageNgStore.open(a.getApplicationContext()).add(selected,m,target,comment),rule->{
                modal.dialog.dismiss();
                Toast.makeText(a,"画像NGを登録しました。",Toast.LENGTH_SHORT).show();
                if(onChanged!=null)onChanged.run();
            },()->{if(modal.dialog.isShowing())modal.busy(false);});
        });
        modal.show();
    }
    private static String name(ImageNgStore.Rule r){
        return "画像NG "+r.id.substring(0,8);
    }
    private static String memoLabel(ImageNgStore.Rule r){
        return r.memo.trim().isEmpty()?"メモなし":r.memo;
    }
    /** Rule management is independent of the Flutter catalog integration. */
    public static void showManagement(Activity a,Runnable onChanged){
        if(!active(a))return;
        run(a,()->ImageNgStore.open(a.getApplicationContext()).list(),rules->{
            ImageNgStyle style=new ImageNgStyle(a);
            if(rules.isEmpty()){
                newModalMessage(style,"画像NG管理","登録済みの画像NGはありません。",null,"閉じる");
                return;
            }
            DateFormat date=DateFormat.getDateTimeInstance(DateFormat.SHORT,DateFormat.SHORT);
            ListView list=new ListView(a);
            list.setDivider(new android.graphics.drawable.ColorDrawable((style.secondary&0xffffff)|0x30000000));
            list.setDividerHeight(style.dp(1));list.setSelector(style.ripple());
            list.setAdapter(new BaseAdapter(){
                public int getCount(){return rules.size();}
                public Object getItem(int i){return rules.get(i);}
                public long getItemId(int i){return i;}
                public android.view.View getView(int i,android.view.View recycled,ViewGroup parent){
                    ImageNgStore.Rule r=rules.get(i);
                    LinearLayout row=style.column();row.setPadding(0,style.dp(12),0,style.dp(12));
                    TextView memo=style.label(memoLabel(r),16,r.memo.trim().isEmpty()?style.secondary:style.foreground,true);
                    memo.setMaxLines(3);memo.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    row.addView(memo);
                    row.addView(style.label(name(r)+" / "+(r.enabled?"有効":"無効")+" / "+boardName(r.scope)+" / "+
                            (r.matchMode==ImageNgStore.Mode.SIMILAR?"類似":"完全一致"),12,style.secondary,false));
                    row.addView(style.label(date.format(new Date(r.createdAt))+" / "+r.features.sha256.substring(0,12)+"…",12,style.secondary,false));
                    return row;
                }
            });
            LinearLayout container=style.column();
            int height=Math.min(style.dp(144)*rules.size(),(int)(a.getResources().getDisplayMetrics().heightPixels*.48f));
            container.addView(list,new LinearLayout.LayoutParams(-1,height));
            ImageNgStyle.Modal modal=style.new Modal("画像NG管理（"+rules.size()+"件）",container,null,"閉じる");
            list.setOnItemClickListener((parent,v,which,id)->{modal.dialog.dismiss();manageRule(a,rules.get(which),onChanged);});
            modal.show();
        },null);
    }
    private static ImageNgStyle.Modal newModalMessage(ImageNgStyle style,String title,String message,String cancel,String confirm){
        TextView body=style.label(message,16,style.foreground,false);
        ImageNgStyle.Modal modal=style.new Modal(title,style.scroll(body),cancel,confirm);
        modal.show();return modal;
    }

    private static void manageRule(Activity a,ImageNgStore.Rule rule,Runnable onChanged){
        ImageNgStyle style=new ImageNgStyle(a);
        LinearLayout body=style.column();
        label(style,body,"メモ："+memoLabel(rule));
        ImageNgStyle.Modal modal=style.new Modal(name(rule),style.scroll(body),"一覧へ",null);
        String[] actions={"メモを編集",rule.enabled?"無効にする":"有効にする","削除する"};
        for(int i=0;i<actions.length;i++){
            final int action=i;
            TextView row=style.label(actions[i],16,style.foreground,false);
            row.setMinHeight(style.dp(48));row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setBackground(style.ripple());row.setClickable(true);row.setFocusable(true);
            body.addView(row,new LinearLayout.LayoutParams(-1,-2));
            row.setOnClickListener(v->{
                modal.dialog.dismiss();
                if(action==0)editMemo(a,rule,onChanged);
                else if(action==1)mutate(a,rule,false,onChanged);
                else {
                    ImageNgStyle.Modal confirm=newModalMessage(style,"画像NGを削除しますか？",
                        name(rule),"キャンセル","削除");
                    confirm.negative.setOnClickListener(x->{confirm.dialog.dismiss();manageRule(a,rule,onChanged);});
                    confirm.positive.setOnClickListener(x->{confirm.dialog.dismiss();mutate(a,rule,true,onChanged);});
                }
            });
        }
        modal.negative.setOnClickListener(v->{modal.dialog.dismiss();showManagement(a,onChanged);});
        modal.show();
    }
    private static void editMemo(Activity a,ImageNgStore.Rule rule,Runnable onChanged){
        ImageNgStyle style=new ImageNgStyle(a);
        LinearLayout body=style.column();
        EditText memo=style.memo(rule.memo);memo.setSelection(memo.length());body.addView(memo);
        ImageNgStyle.Modal modal=style.new Modal("メモを編集",style.scroll(body),"キャンセル","保存");
        modal.negative.setOnClickListener(v->{modal.dialog.dismiss();manageRule(a,rule,onChanged);});
        modal.positive.setOnClickListener(v->{
            final String value=memo.getText().toString();
            modal.busy(true);
            run(a,()->{
                if(!ImageNgStore.open(a.getApplicationContext()).setMemo(rule.id,value))
                    throw new IllegalStateException("Rule no longer exists");
                return true;
            },ok->{modal.dialog.dismiss();showManagement(a,onChanged);},
                ()->{if(modal.dialog.isShowing())modal.busy(false);});
        });
        modal.show();
    }
    private static void mutate(Activity a,ImageNgStore.Rule rule,boolean delete,Runnable onChanged){
        run(a,()->{
            ImageNgStore store=ImageNgStore.open(a.getApplicationContext());
            boolean ok=delete?store.remove(rule.id):store.setEnabled(rule.id,!rule.enabled);
            if(!ok)throw new IllegalStateException("Rule no longer exists");
            return ok;
        },ok->{
            if(onChanged!=null)onChanged.run();
            showManagement(a,onChanged);
        },()->showManagement(a,onChanged));
    }
}
