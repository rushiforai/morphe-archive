/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.*;
import android.content.*;
import android.os.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import app.zaxor.extension.zalo.chat.*;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import java.util.*;
import java.lang.reflect.*;
import static app.zaxor.extension.zalo.settings.Wave901.*;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;
import static app.zaxor.extension.zalo.settings.Studio.*;

public final class ComposerTools {
    static final ThreadLocal<Object> releasing=new ThreadLocal<>();
    static final Map<EditText,Countdown> pending=new WeakHashMap<>();
    static boolean eligible(String raw){return raw!=null&&!raw.trim().isEmpty()&&!raw.startsWith("/hen ")&&!raw.startsWith("/txt ");}
    static boolean due(long now,long deadline){return now>=deadline&&now-deadline<=1200;}
    static final class Countdown implements Runnable, TextWatcher,View.OnAttachStateChangeListener {
        final Object host;final EditText editor;final String ac,id,raw;final long deadline;
        final Button button;final PopupWindow popup;boolean finished;
        Countdown(Object h,EditText e,String a,String i,String text){
            host=h;editor=e;ac=a;id=i;raw=text;deadline=SystemClock.elapsedRealtime()+7000;
            button=new Button(e.getContext());button.setAllCaps(false);button.setOnClickListener(v->stop());
            popup=new PopupWindow(button,-2,-2,false);popup.setOnDismissListener(this::stop);
        }
        void begin(){pending.put(editor,this);editor.addTextChangedListener(this);editor.addOnAttachStateChangeListener(this);
            button.setText(label(editor.getContext(),"Cancel send","Hủy gửi")+" · 7 s");
            popup.showAtLocation(editor,Gravity.TOP|Gravity.CENTER_HORIZONTAL,0,(int)(60*editor.getResources().getDisplayMetrics().density));run();}
        void stop(){if(finished)return;finished=true;main.removeCallbacks(this);pending.remove(editor);editor.removeTextChangedListener(this);editor.removeOnAttachStateChangeListener(this);popup.dismiss();}
        public void run(){if(finished)return;
            try{Context c=editor.getContext();long now=SystemClock.elapsedRealtime();
                if(!enabled(c,"undo")||!active(editor)||!raw.contentEquals(editor.getText())||!accessible(c,ac,id)||!id.equals(conv(host))||editor(host)!=editor){stop();return;}
                if(now<deadline){button.setText(label(c,"Cancel send","Hủy gửi")+" · "+((deadline-now+999)/1000)+" s");main.postDelayed(this,Math.min(250,deadline-now));return;}
                stop();if(!due(now,deadline))return;
                try{releasing.set(host);call(host,ConfirmSendGuard.bakedSendMethodName(),new Class<?>[0]);}finally{releasing.remove();}
            }catch(Exception | LinkageError ex){stop();}
        }
        public void beforeTextChanged(CharSequence s,int start,int count,int after){}
        public void onTextChanged(CharSequence s,int start,int before,int count){stop();}
        public void afterTextChanged(Editable text){}
        public void onViewAttachedToWindow(View v){}
        public void onViewDetachedFromWindow(View v){stop();}
    }
    public static boolean delay(Object host){
        if(host==null||releasing.get()==host)return false;Countdown next=null;
        try{Context c=ctx();if(!enabled(c,"undo"))return false;
            Field bypass=ConfirmSendGuard.class.getDeclaredField("BYPASS_ONCE");bypass.setAccessible(true);
            if(Boolean.TRUE.equals(((ThreadLocal<?>)bypass.get(null)).get()))return false;
            EditText e=editor(host);if(e==null)return false;String raw=e.getText().toString();if(!eligible(raw)||(on(c,ConversationTools.TEXT)&&ConversationTools.payload(raw)!=null))return false;
            Countdown prior=pending.get(e);if(prior!=null){prior.stop();return true;}
            String ac=account(),id=conv(host);if(!active(e)||!accessible(c,ac,id)){note(c,label(c,"Draft kept. Reopen this chat.","Đã giữ bản nháp. Mở lại chat."));return true;}
            Transparency.hit("undo");next=new Countdown(host,e,ac,id,raw);next.begin();return true;
        }catch(Exception|LinkageError ex){if(next!=null)next.stop();Context c=ctx();if(c!=null)note(c,label(c,"Delay unavailable. Draft retained.","Chưa thể hẹn gửi. Đã giữ bản nháp."));return true;}
    }
    static String transform(int index,String input,long when){return switch(index){
        case 1 -> new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm",Locale.getDefault()).format(new Date(when));
        case 2 -> "• "+input.replace("\n","\n• ");case 3 -> input.toUpperCase(Locale.getDefault());case 4 -> input.toLowerCase(Locale.getDefault());
        case 5 -> Integer.toString(input.codePointCount(0,input.length()));default -> input;};}
    static void replace(EditText e,int start,int end,String value){e.getText().replace(start,end,value);e.setSelection(Math.min(e.length(),start+value.length()));}
    static void translate(Activity a,String source,EditText editor,int start,int end){
        if(a==null||source==null||source.trim().isEmpty()||source.length()>3500){if(a!=null)note(a,label(a,"Choose 1 to 3,500 characters","Chọn từ 1 đến 3.500 ký tự"));return;}
        String ac=account();String original=editor==null?null:editor.getText().toString();
        String[] langs={"vi","en","zh-CN","ja","ko","fr","de","th"};
        new AlertDialog.Builder(a).setTitle(label(a,"Send selected text to Google Translate?","Gửi đoạn chữ đã chọn tới Google Dịch?"))
            .setItems(new String[]{"Tiếng Việt","English","中文","日本語","한국어","Français","Deutsch","ไทย"},(d,i)->{
                if(!enabled(a,"translate")||!Objects.equals(ac,account()))return;
                io.execute(()->{try{Method m=MessageTranslator.class.getDeclaredMethod("fetchTranslation",String.class,String.class);m.setAccessible(true);
                    MessageTranslator.TranslationResult result=(MessageTranslator.TranslationResult)m.invoke(null,source,langs[i]);
                    if(result==null||result.text==null||result.text.isEmpty())throw new IllegalStateException();
                    main.post(()->{if(a.isFinishing()||a.isDestroyed()||!enabled(a,"translate")||!Objects.equals(ac,account())||a!=ZaloEnv.resumedActivity(a))return;
                        if(editor!=null&&(!editor.isAttachedToWindow()||!editor.isShown()||!original.contentEquals(editor.getText())))return;
                        AlertDialog.Builder preview=new AlertDialog.Builder(a).setTitle(label(a,"Translation","Bản dịch")).setMessage(result.text).setNegativeButton(android.R.string.cancel,null);
                        if(editor!=null)preview.setPositiveButton(label(a,"Insert into draft","Thay đoạn đã chọn"),(p,w)->{
                            if(editor.isAttachedToWindow()&&editor.isShown()&&Objects.equals(ac,account())&&enabled(a,"translate")&&original.contentEquals(editor.getText()))replace(editor,start,end,result.text);
                        });preview.show();});
                }catch(Exception|LinkageError ex){note(a,label(a,"Translation unavailable","Không thể dịch lúc này"));}});
            }).setNegativeButton(android.R.string.cancel,null).show();
    }
    static void actions(FrameLayout bar){
        try{Context c=bar.getContext();Activity a=ZaloEnv.topActivity(c);if(a==null)return;
            EditText e=bar.findViewById(c.getResources().getIdentifier("chatinput_text","id",c.getPackageName()));if(e==null)return;
            List<Integer> ids=new ArrayList<>();List<String> labels=new ArrayList<>();
            for(int i=0;i<SHORTCUTS.length;i++)if((i==0?enabled(c,"translate"):enabled(c,"toolbar"))&&(!enabled(c,"toolbar")||ZaxorPrefs.of(c).getBoolean(PREFIX+"button_"+i,true))){ids.add(i);labels.add(label(c,EN[i],VI[i]));}
            if(LocalPolicy.onHere(c,"copy")){ids.add(6);labels.add(label(c,"Checked copy","Sao chép có kiểm tra"));}
            if(enabled(c,"shelf")){ids.add(7);labels.add(Studio.title(c,"shelf"));}
            if(ids.isEmpty()){note(c,label(c,"Select a shortcut in Settings","Chọn nút trong Cài đặt"));return;}
            new AlertDialog.Builder(a).setItems(labels.toArray(new String[0]),(d,j)->{
                int action=ids.get(j);
                if(action==7){if(enabled(c,"shelf"))DraftShelf.open(a,e);return;}
                if(!e.isShown()||!(action==6?LocalPolicy.onHere(c,"copy"):enabled(c,action==0?"translate":"toolbar")))return;
                int left=Math.max(0,Math.min(e.getSelectionStart(),e.getSelectionEnd())),right=Math.max(left,Math.max(e.getSelectionStart(),e.getSelectionEnd()));
                if(left==right&&action!=1&&action!=2){left=0;right=e.length();}
                if(action==6){LocalPolicy.copy(a,e,left,right);return;}Transparency.hit(action==0?"translate":"toolbar");
                String text=e.getText().subSequence(left,right).toString();if(action==0){translate(a,text,e,left,right);return;}
                String result=transform(action,text,System.currentTimeMillis());if(action==5)note(a,result+label(a," characters"," ký tự"));else replace(e,left,right,result);
            }).show();
        }catch(RuntimeException ignored){}
    }
    public static void toolbar(FrameLayout bar,LinearLayout group){
        if(bar==null||group==null)return;group.post(()->{try{
            Context c=bar.getContext();String tag="lab901d.shortcuts";View prior=group.findViewWithTag(tag);if(prior!=null)group.removeView(prior);
            if(!enabled(c,"toolbar")&&!enabled(c,"translate")&&!LocalPolicy.onHere(c,"copy")&&!enabled(c,"shelf"))return;
            ImageButton b=new ImageButton(c);b.setTag(tag);b.setImageResource(android.R.drawable.ic_menu_edit);b.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            b.setContentDescription(label(c,"Composer shortcuts","Công cụ soạn tin"));b.setOnClickListener(v->actions(bar));int side=(int)(48*c.getResources().getDisplayMetrics().density);
            group.addView(b,new LinearLayout.LayoutParams(side,side));
        }catch(RuntimeException ignored){}});
    }
}
