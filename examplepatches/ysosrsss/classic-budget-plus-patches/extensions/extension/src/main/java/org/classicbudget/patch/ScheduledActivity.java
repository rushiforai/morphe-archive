package org.classicbudget.patch;

import android.app.*;
import android.content.*;
import android.database.Cursor;
import android.os.Bundle;
import android.text.*;
import android.view.View;
import android.widget.*;
import java.math.BigDecimal;
import java.util.*;

/** Editor of schedule definitions. Posting occurrences stays with the original sync gate. */
public final class ScheduledActivity extends PlusScreen {
    ScheduledStore store; LinearLayout body; TextView status; EditText search; boolean editing;
    static String tr(String en,String pl){return PlusLang.tr(en,pl);}
    /** Amount as text in the Plus language (-36,99 in Polish), like the bank review. Input fields keep the dot. */
    static String shown(long amount){java.text.NumberFormat f=java.text.NumberFormat.getNumberInstance(PlusLang.textLocale());f.setMinimumFractionDigits(2);f.setMaximumFractionDigits(2);return f.format(BigDecimal.valueOf(amount,2));}
    protected void onCreate(Bundle state){super.onCreate(state);PlusEdition.mark(this);setTitle(tr("Scheduled transactions","Zlecenia stałe"));whenBudgetFree(screen(),true,this::list);}
    LinearLayout screen() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = px(16);
        content.setPadding(padding, padding, padding, padding);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        if (SyncStatusActivity.available(this)) page.addView(new SyncNoticeView(this));
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(page);
        return content;
    }
    void note(LinearLayout l,String text){TextView t=new TextView(this);t.setText(text);t.setPadding(0,12,0,12);l.addView(t);}
    Button button(LinearLayout l,String text,String desc,View.OnClickListener click){Button b=PlusUi.style(new Button(this),"schedule-save".equals(desc));b.setText(text);b.setTextSize(15);b.setMinHeight(px(48));PlusUi.id(b, desc);b.setOnClickListener(click);l.addView(b);return b;}
    int px(int value){return (int)(value*getResources().getDisplayMetrics().density);}
    String frequencyName(String raw){String[] en={"Once","Daily","Weekly","Every 2 weeks","Twice a month","Every 4 weeks","Monthly","Every 2 months","Every 3 months","Every 4 months","Every 6 months","Yearly","Every 2 years"};String[] pl={"Jednorazowo","Codziennie","Co tydzień","Co 2 tygodnie","Dwa razy w miesiącu","Co 4 tygodnie","Co miesiąc","Co 2 miesiące","Co 3 miesiące","Co 4 miesiące","Co 6 miesięcy","Co rok","Co 2 lata"};int at=Arrays.asList(ScheduledStore.FREQUENCIES).indexOf(raw);return at<0?raw:tr(en[at],pl[at]);}
    public void onBackPressed(){if(editing)list();else super.onBackPressed();}
    EditText field(LinearLayout l,String label,String value,String desc){note(l,label);EditText e=new EditText(this);e.setSingleLine(true);e.setText(value);PlusUi.labelled(e, desc, l.getChildAt(l.getChildCount()-1));l.addView(e);return e;}
    void problem(Throwable e){while(e.getCause()!=null)e=e.getCause();new PlusTheme.Alert(this).setMessage(e.getMessage()==null?e.getClass().getSimpleName():e.getMessage()).setPositiveButton("OK",null).show();}
    static final int TEXT = 0xFF212121, MUTED = 0xFF6E6E6E, OUT = 0xFFC44030, IN = 0xFF2E7D32, LINE = 0xFFE0E4E7, ACCENT = 0xFF14424F;

    /** Small outlined action like Budgeting (076): 48dp touch height, smaller pill drawn. */
    TextView chip(LinearLayout l, String text, String desc, View.OnClickListener click) {
        TextView c = new TextView(this);
        c.setText(text); c.setTextSize(13); c.setTextColor(ACCENT); c.setSingleLine(true);
        c.setGravity(android.view.Gravity.CENTER); PlusUi.id(c, desc); c.setOnClickListener(click);
        android.graphics.drawable.GradientDrawable pill = new android.graphics.drawable.GradientDrawable();
        pill.setColor(0xFFFFFFFF); pill.setStroke(px(1), 0xFFA0B0B8); pill.setCornerRadius(px(16));
        c.setBackground(new android.graphics.drawable.InsetDrawable(pill, 0, px(6), 0, px(6)));
        // After setBackground: an InsetDrawable replaces the view padding with its insets.
        c.setPadding(px(14), px(6), px(14), px(6));
        c.setMinHeight(px(48));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2); lp.setMarginEnd(px(8));
        l.addView(c, lp);
        return c;
    }

    void list(){
        editing=false;setTitle(tr("Scheduled transactions","Zlecenia stałe"));
        LinearLayout l=screen();
        LinearLayout actions=new LinearLayout(this);
        HorizontalScrollView actionScroll=new HorizontalScrollView(this);actionScroll.setHorizontalScrollBarEnabled(false);actionScroll.addView(actions);l.addView(actionScroll);
        chip(actions, tr("Upcoming", "Nadchodzące"), "schedule-preview", view -> {
            startActivity(new android.content.Intent(this, ReportsActivity.class).putExtra("schedule-preview", true));
        });
        try{store=ScheduledStore.open(this);}catch(Exception e){note(l,e.getMessage());button(l,tr("Open budget","Otwórz budżet"),"schedule-open-budget",new View.OnClickListener(){public void onClick(View v){startActivity(new Intent().setClassName(getPackageName(),"com.youneedabudget.ynab.app.OverviewActivity"));finish();}});return;}
        // Plus end dates: one occurrence left -> Once, after the end -> removed (ScheduleEnd).
        List<String> ended=store.applyEndDates();
        if(!ended.isEmpty())new PlusTheme.Alert(this).setTitle(tr("Schedule end dates","Daty końca zleceń")).setMessage(TextUtils.join("\n",ended)).setPositiveButton("OK",null).show();
        List<String> clashes=ScheduleConflict.notices(store.db);
        if(!clashes.isEmpty()){
            new PlusTheme.Alert(this).setTitle(tr("Changed on two devices","Zmienione na dwóch urządzeniach"))
                .setMessage(TextUtils.join("\n\n",clashes)+"\n\n"+ScheduleConflict.hint(store.db))
                .setPositiveButton("OK",(dialog,which)->ScheduleConflict.noticesRead(store.db)).show();
        }
        chip(actions,tr("+ Schedule","+ Zlecenie"),"schedule-add",new View.OnClickListener(){public void onClick(View v){edit(null,false);}});
        chip(actions,tr("+ Transfer","+ Transfer"),"schedule-add-transfer",new View.OnClickListener(){public void onClick(View v){edit(null,true);}});
        search=new EditText(this);search.setSingleLine(true);search.setHint(tr("Search payee, account, memo","Szukaj płatnika, konta, notatki"));PlusUi.id(search, "schedule-search");search.setTextSize(15);l.addView(search);
        body=new LinearLayout(this);body.setOrientation(1);l.addView(body);
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){} public void onTextChanged(CharSequence s,int a,int b,int c){rows(s.toString());}public void afterTextChanged(Editable e){}});
        rows("");
        TextView about=new TextView(this);about.setTextSize(11);about.setTextColor(MUTED);about.setPadding(0,px(16),0,0);
        about.setText((PlusEdition.TEST_ONLY?tr("TEST and COPY budgets only. ","Tylko budżety TEST i COPY. "):"")
            +tr("Here you change the plan; YNAB enters the payment on its day (with WebDAV or a folder: the desktop app). Splits and linked transfers are read-only.","Tu zmieniasz plan, a płatność YNAB wpisze w dniu terminu (przy WebDAV lub folderze: aplikacja na komputerze). Podziały i powiązane transfery są tylko do odczytu."));
        l.addView(about);
        l.setFocusableInTouchMode(true);l.requestFocus();
    }

    // Amounts follow the Plus language like the dates (day()), not the phone's locale: -15,99 next to "8 gru 2026".
    String money(long cents){return shown(cents);}

    String day(String iso){try{return new java.text.SimpleDateFormat("d MMM yyyy",PlusLang.textLocale()).format(ReportData.day(iso).getTime());}catch(Exception bad){return iso;}}

    /** One compact row per schedule (076): payee and amount, then date, repeat and account; the whole row opens it. */
    void rows(String query){body.removeAllViews();try{int count=0;for(final ScheduledStore.Entry e:store.entries()){
        String label=e.date+" · "+frequencyName(e.frequency)+"\n"+e.accountName+" · "+(e.payeeName==null?"":e.payeeName)+"\n"+shown(e.amount)+" · "+(e.memo==null?"":e.memo);
        if(!SearchText.matches(label,query))continue;count++;
        LinearLayout row=new LinearLayout(this);row.setOrientation(1);row.setPadding(0,px(10),0,px(10));row.setMinimumHeight(px(56));
        PlusUi.id(row, "schedule-row:"+e.guid);
        row.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(e.complex)details(e);else edit(e,false);}});
        android.util.TypedValue ripple=new android.util.TypedValue();
        if(android.os.Build.VERSION.SDK_INT>=23&&getTheme().resolveAttribute(android.R.attr.selectableItemBackground,ripple,true))row.setForeground(getDrawable(ripple.resourceId));
        LinearLayout top=new LinearLayout(this);top.setGravity(android.view.Gravity.CENTER_VERTICAL);
        TextView title=new TextView(this);title.setText(e.transfer&&e.targetAccountName!=null?tr("Transfer → ","Transfer → ")+e.targetAccountName:e.payeeName==null||e.payeeName.isEmpty()?tr("No payee","Bez płatnika"):e.payeeName);title.setTextSize(16);title.setTextColor(TEXT);title.setTypeface(null,android.graphics.Typeface.BOLD);title.setSingleLine(true);title.setEllipsize(TextUtils.TruncateAt.END);
        top.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        TextView amount=new TextView(this);amount.setText((e.amount>0?"+":"")+money(e.amount));amount.setTextSize(16);amount.setTextColor(e.amount<0?OUT:IN);amount.setPadding(px(8),0,0,0);
        top.addView(amount);row.addView(top);
        String second=day(e.date)+"  ·  "+frequencyName(e.frequency)+"  ·  "+e.accountName;
        // A simple transfer names its target in the title; only splits and linked transfers need this line.
        if(e.complex||(e.transfer&&e.targetAccountName==null))second+="\n"+structure(e)+(e.complex?tr(" · read-only"," · tylko odczyt"):"");
        String plainMemo=ScheduleEnd.strip(e.memo);
        if(!plainMemo.isEmpty())second+="\n"+plainMemo;
        String end=ScheduleEnd.parse(e.memo);
        if(end!=null)second+="\n"+endSummary(e.date,e.frequency,e.twiceDay,end);
        // The computer enters it also without a category (WebDAV, folder); the phone cannot (see ScheduledStore.refused).
        if(e.lacksCategory&&app.classicbudget.extension.SyncGate.scheduledAllowed())second+="\n"+(e.transfer||e.complex
            ?tr("⚠ No category: the phone cannot enter it. Choose one in YNAB on the computer.","⚠ Bez kategorii: telefon tego nie wpisze. Wybierz kategorię w YNAB na komputerze.")
            :tr("⚠ No category: the phone cannot enter it. Tap to choose one.","⚠ Bez kategorii: telefon tego nie wpisze. Dotknij i wybierz kategorię."));
        if(e.unbalanced&&app.classicbudget.extension.SyncGate.scheduledAllowed())second+="\n"
            +tr("⚠ The parts do not add up to the amount: the phone cannot enter it. Correct it in YNAB on the computer.","⚠ Części nie dają całej kwoty: telefon tego nie wpisze. Popraw to w YNAB na komputerze.");
        TextView meta=new TextView(this);meta.setText(second);meta.setTextSize(13);meta.setTextColor(MUTED);meta.setPadding(0,px(2),0,0);row.addView(meta);
        body.addView(row,new LinearLayout.LayoutParams(-1,-2));
        View divider=new View(this);divider.setBackgroundColor(LINE);body.addView(divider,new LinearLayout.LayoutParams(-1,Math.max(1,px(1)/2)));
    }if(count==0)note(body,tr("No schedules match.","Brak pasujących zleceń."));}catch(Exception e){problem(e);}}
    /** 43,00 or 43.00 without a sign and grouping, with the decimal mark of the Plus language. */
    static String plain(long amount){
        String text=BigDecimal.valueOf(Math.abs(amount),2).toPlainString();
        return PlusLang.polish()?text.replace('.',','):text;
    }
    RadioGroup direction(LinearLayout l,boolean inflow){
        RadioGroup group=new RadioGroup(this);group.setOrientation(LinearLayout.HORIZONTAL);group.setPadding(0,px(8),0,0);
        String[] names={tr("Outflow","Wydatek"),tr("Inflow","Wpływ")},ids={"schedule-outflow","schedule-inflow"};
        for(int i=0;i<2;i++){
            RadioButton b=new RadioButton(this);b.setId(View.generateViewId());b.setText(names[i]);b.setTextSize(16);b.setMinHeight(px(48));PlusUi.id(b,ids[i]);
            RadioGroup.LayoutParams place=new RadioGroup.LayoutParams(-2,-2);place.setMarginEnd(px(24));group.addView(b,place);
            if((i==1)==inflow)group.check(b.getId());
        }
        l.addView(group);
        return group;
    }
    static long typed(String text) throws Exception {
        if(text.trim().isEmpty())throw new Exception(tr("Enter an amount","Podaj kwotę"));
        try{return TypedAmount.parse(text,PlusLang.textLocale()).movePointRight(2).longValueExact();}
        catch(ArithmeticException|NumberFormatException invalid){throw new Exception(tr("Enter an amount with up to two decimal places","Podaj kwotę z maksymalnie dwoma miejscami po przecinku"));}
    }
    String structure(ScheduledStore.Entry e){
        String text=e.targetAccountName==null?"":tr("Transfer to ","Transfer na ")+e.targetAccountName;
        if(e.splitParts>0)text+=(text.isEmpty()?"":"\n")+tr("Category split: ","Podział kategorii: ")+e.splitParts+tr(" parts"," części");
        return text.isEmpty()?tr("Linked transfer","Powiązany transfer"):text;
    }
    void details(ScheduledStore.Entry e){new PlusTheme.Alert(this).setTitle(tr("Schedule details","Szczegóły zlecenia"))
        .setMessage(day(e.date)+" · "+frequencyName(e.frequency)+"\n"+e.accountName+"\n"+shown(e.amount)+"\n\n"+structure(e)+"\n\n"+tr("Editing this structure is not supported yet. Its linked entries must be changed together. Edit it in the desktop app for now.","Edycja tej struktury nie jest jeszcze obsługiwana. Powiązane wpisy muszą zmieniać się razem. Na razie edytuj ją w aplikacji komputerowej."))
        .setPositiveButton(tr("Close","Zamknij"),null).show();}
    final class Pick {long id;String name;Button button;}
    Pick choice(LinearLayout l,String label,String desc,final List<String[]> choices,long selected){
        // Without a match nothing is chosen for the person: the first category of the list would be a guess saved as a fact.
        final Pick p=new Pick();p.id=selected;for(String[] c:choices)if(Long.parseLong(c[0])==selected)p.name=c[1];
        note(l,label);p.button=choose(l,p.name==null?tr("Choose…","Wybierz…"):p.name,desc,new View.OnClickListener(){public void onClick(View v){
            LinearLayout box=new LinearLayout(ScheduledActivity.this);box.setOrientation(1);box.setPadding(px(20),px(4),px(20),0);final EditText filter=new EditText(ScheduledActivity.this);filter.setSingleLine();filter.setHint(tr("Search","Szukaj"));box.addView(filter);final ListView list=new ListView(ScheduledActivity.this);box.addView(list,PlusUi.shrinking(PlusUi.dp(ScheduledActivity.this,360)));
            final List<String[]> shown=new ArrayList<String[]>();// A row without an id is the heading of a group of categories, as in Budgeting.
            final ArrayAdapter<String> adapter=new ArrayAdapter<String>(ScheduledActivity.this,android.R.layout.simple_list_item_1){
                public boolean areAllItemsEnabled(){return false;}
                public boolean isEnabled(int at){return shown.get(at)[0]!=null;}
                public int getViewTypeCount(){return 2;}
                public int getItemViewType(int at){return shown.get(at)[0]==null?1:0;}
                public View getView(int at,View old,android.view.ViewGroup parent){
                    TextView row=(TextView)super.getView(at,old,parent);
                    if(shown.get(at)[0]==null){row.setTextSize(13);row.setTypeface(null,android.graphics.Typeface.BOLD);row.setTextColor(AddonTheme.actionColor(ScheduledActivity.this));row.setMinHeight(px(32));row.setMinimumHeight(px(32));row.setGravity(android.view.Gravity.BOTTOM);}
                    return row;
                }
            };
            list.setDivider(null);list.setAdapter(adapter);
            final Runnable refresh=new Runnable(){public void run(){
                shown.clear();adapter.clear();String group=null;
                for(String[] c:choices){
                    if(!SearchText.matches(c[1],filter.getText().toString()))continue;
                    String of=c.length>2?c[2]:null;
                    if(of!=null&&!of.equals(group)){shown.add(new String[]{null,of});adapter.add(of);}
                    group=of;shown.add(c);adapter.add(of==null?c[1]:c[3]);
                }
            }};refresh.run();
            filter.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){refresh.run();}public void afterTextChanged(Editable e){}});
            final AlertDialog dialog=new PlusTheme.Alert(ScheduledActivity.this).setTitle(label).setView(box).setNegativeButton(tr("Cancel","Anuluj"),null).create();list.setOnItemClickListener(new AdapterView.OnItemClickListener(){public void onItemClick(AdapterView<?> a,View v,int at,long id){p.id=Long.parseLong(shown.get(at)[0]);p.name=shown.get(at)[1];p.button.setText(p.name+"  ▾");dialog.dismiss();}});dialog.show();
        }});return p;
    }
    List<String[]> options(String sql){List<String[]> out=new ArrayList<String[]>();try(Cursor c=store.db.rawQuery(sql,null)){while(c.moveToNext())out.add(new String[]{c.getString(0),c.getString(1)});}return out;}
    /** Categories with their group; the two income ones have fixed English names in the budget. */
    List<String[]> categories(){
        List<String[]> out=new ArrayList<String[]>();
        String sql="SELECT c._id,c.guid,m.name,c.name FROM categoryTable c LEFT JOIN masterCategoryTable m ON m._id=c.masterCategoryId"
            +" WHERE c.deleted=0 AND (m.deleted=0 OR m._id IS NULL) AND c.guid!='Category/__Split__' ORDER BY m.sequence,c.sequence";
        try(Cursor c=store.db.rawQuery(sql,null)){while(c.moveToNext()){
            String guid=c.getString(1),group=ReportTable.localized(c.getString(2)),name=ReportTable.localized(c.getString(3));
            String income="Category/__ImmediateIncome__".equals(guid)?tr("Income for this month","Dochód na ten miesiąc")
                :"Category/__DeferredIncome__".equals(guid)?tr("Income for next month","Dochód na następny miesiąc"):null;
            out.add(income!=null||group==null?new String[]{c.getString(0),income!=null?income:name}
                :new String[]{c.getString(0),group+": "+name,group,name});
        }}
        return out;
    }
    /** A choice in the form: its value on the left with ▾, the same for a date, a list and an account. */
    Button choose(LinearLayout l,String value,String desc,View.OnClickListener click){
        Button b=button(l,value+"  ▾",desc,click);b.setGravity(android.view.Gravity.START|android.view.Gravity.CENTER_VERTICAL);return b;
    }
    /** A day in words ("10 Dec 2026"); a tap opens the calendar. [none]: the text of "no day", when that is allowed. */
    final class Day {String iso;Button button;Runnable changed=()->{};}
    Day day(LinearLayout l,String label,String desc,String iso,final String none){
        final Day d=new Day();d.iso=iso==null?"":iso;note(l,label);
        d.button=choose(l,d.iso.isEmpty()?none:day(d.iso),desc,v->PlusUi.pickDate(this,d.iso,none,chosen->{
            d.iso=chosen;d.button.setText((chosen.isEmpty()?none:day(chosen))+"  ▾");d.changed.run();}));
        return d;
    }
    final class Often {int at;Button button;Runnable changed=()->{};}
    Often often(LinearLayout l,String raw){
        final Often o=new Often();o.at=Math.max(0,Arrays.asList(ScheduledStore.FREQUENCIES).indexOf(raw));
        final String[] names=new String[ScheduledStore.FREQUENCIES.length];for(int i=0;i<names.length;i++)names[i]=frequencyName(ScheduledStore.FREQUENCIES[i]);
        note(l,tr("Repeat","Częstotliwość"));
        o.button=choose(l,names[o.at],"schedule-frequency",v->new PlusTheme.Alert(this).setTitle(tr("Repeat","Częstotliwość"))
            .setSingleChoiceItems(names,o.at,(d,i)->{o.at=i;o.button.setText(names[i]+"  ▾");d.dismiss();o.changed.run();})
            .setNegativeButton(tr("Cancel","Anuluj"),null).show());
        return o;
    }
    void edit(final ScheduledStore.Entry old,final boolean newTransfer){
        editing=true;setTitle(newTransfer?tr("New scheduled transfer","Nowy zaplanowany transfer"):old==null?tr("New schedule","Nowe zlecenie"):tr("Edit schedule","Edytuj zlecenie"));
        LinearLayout l=screen();final ScheduledStore.Entry e=old==null?new ScheduledStore.Entry():old;
        if(newTransfer)e.transfer=true;
        final long savedAccount=e.account;
        if(old==null){Calendar c=Calendar.getInstance();c.add(Calendar.DAY_OF_MONTH,1);e.date=ReportData.iso(c);e.frequency="Monthly";}
        final Day date=day(l,tr("Next date","Następna data"),"schedule-date",e.date,null);
        final Often frequency=often(l,e.frequency);
        final Pick account;
        final Pick payee;
        final Pick category;
        final Pick target;
        final String fixedStructure;
        if(newTransfer){
            // New transfer: source on budget; category only for an off-budget target (checked on save).
            fixedStructure=null;
            payee=null;
            List<String[]> sources=options("SELECT _id,name FROM accountTable WHERE deleted=0 AND onBudget=1 ORDER BY hidden,sequence");
            account=choice(l,tr("From account (on budget)","Z konta (budżetowego)"),"schedule-account",sources,sources.isEmpty()?0:Long.parseLong(sources.get(0)[0]));
            target=choice(l,tr("To account","Na konto"),"schedule-target",options("SELECT _id,name FROM accountTable WHERE deleted=0 ORDER BY onBudget DESC,hidden,sequence"),e.target);
            List<String[]> kinds=new ArrayList<String[]>();
            kinds.add(new String[]{"0",tr("No category (target on budget)","Bez kategorii (cel w budżecie)")});
            kinds.addAll(categories());
            category=choice(l,tr("Category (only for an off-budget target)","Kategoria (tylko dla celu poza budżetem)"),"schedule-category",kinds,0);
        } else if(e.transfer){
            target=null;
            // Scheduled transfer: only date, frequency, amount and memo are editable here.
            account=null;
            payee=null;
            category=null;
            fixedStructure=e.accountName+" → "+e.targetAccountName;
            note(l,tr("Transfer (account and target stay as they are)","Transfer (konto i cel pozostają bez zmian)"));
            TextView fixed=new TextView(this);
            fixed.setText(fixedStructure);
            fixed.setTextSize(16);
            PlusUi.id(fixed, "schedule-transfer-fixed");
            l.addView(fixed);
        } else {
            fixedStructure=null;
            target=null;
            List<String[]> accounts=options("SELECT _id,name FROM accountTable WHERE deleted=0 ORDER BY hidden,sequence");
            account=choice(l,tr("Account","Konto"),"schedule-account",accounts,e.id==0&&!accounts.isEmpty()?Long.parseLong(accounts.get(0)[0]):e.account);
            payee=choice(l,tr("Payee","Płatnik"),"schedule-payee",options("SELECT _id,name FROM payeeTable WHERE deleted=0 AND name NOT LIKE 'Transfer : %' ORDER BY name COLLATE NOCASE"),e.payee);
            category=choice(l,tr("Category","Kategoria"),"schedule-category",categories(),e.category);
        }
        // The sign is a choice, not something to remember while typing: "43" used to become an inflow.
        final RadioGroup direction=e.transfer?null:direction(l,e.amount>0);
        final boolean transferIn=e.transfer&&e.amount>0;
        final EditText amount=field(l,tr("Amount","Kwota"),e.id==0&&e.amount==0?"":plain(e.amount),"schedule-amount");PlusUi.amount(amount);
        amount.setSelectAllOnFocus(true);amount.setHint(PlusLang.polish()?"0,00":"0.00");
        final EditText memo=field(l,tr("Memo","Notatka"),ScheduleEnd.strip(e.memo),"schedule-memo");
        final Day endDate=endField(l,e,date,frequency);
        button(l,tr("Review and save","Sprawdź i zapisz"),"schedule-save",new View.OnClickListener(){public void onClick(View v){try{
            e.date=date.iso;e.frequency=ScheduledStore.FREQUENCIES[frequency.at];String end=endDate.iso;
            if(!end.isEmpty()&&ScheduleEnd.remaining(e.date,e.frequency,e.twiceDay,end)<1)throw new Exception(tr("The end date is before the next date.","Data końca jest przed następną datą."));
            // What is missing is named from the top of the form down.
            if(newTransfer){if(target.name==null)throw new Exception(tr("Choose the target account.","Wybierz konto docelowe."));}
            else if(!e.transfer){
                if(account.name==null)throw new Exception(tr("Choose an account.","Wybierz konto."));
                if(payee.name==null&&e.id==0)throw new Exception(tr("Choose a payee.","Wybierz płatnika."));
                if(category.name==null&&(e.id==0||account.id!=savedAccount)&&store.onBudget(account.id))throw new Exception(tr("Choose a category.","Wybierz kategorię."));
            }
            e.memo=ScheduleEnd.with(memo.getText().toString(),end,PlusLang.polish());long value=typed(amount.getText().toString());
            boolean inflow=direction==null?transferIn:direction.getCheckedRadioButtonId()==direction.getChildAt(1).getId();
            // A minus typed by habit still means an outflow.
            e.amount=inflow&&value>0?value:-Math.abs(value);
            String structure;
            if(newTransfer){
                e.account=account.id;
                e.target=target.id;
                e.category=category.id;
                structure=account.name+" → "+target.name+"\n"+category.name;
            } else if(e.transfer){
                structure=fixedStructure;
            } else {
                e.account=account.id;
                e.payee=payee.id;
                e.category=category.id;
                // An existing schedule may have no payee or category (or a removed one); on the same account both stay as they are.
                boolean budgeted=store.onBudget(e.account);if(!budgeted)e.category=0;
                structure=account.name+" · "+(payee.name==null?tr("no payee","bez płatnika"):payee.name)+"\n"
                    +(!budgeted?tr("No category (account off budget)","Bez kategorii (konto poza budżetem)"):category.name==null?tr("No category","Bez kategorii"):category.name);
            }
            PlusUi.hideKeyboard(ScheduledActivity.this);
            new PlusTheme.Alert(ScheduledActivity.this).setTitle(tr("Save schedule?","Zapisać zlecenie?"))
                .setMessage(day(e.date)+" · "+frequencyName(e.frequency)+"\n"+structure+"\n"+shown(e.amount)+"\n"+ScheduleEnd.strip(e.memo)+(ScheduleEnd.parse(e.memo)==null?"\n"+tr("No end date","Bez daty końca"):"\n"+endSummary(e.date,e.frequency,e.twiceDay,ScheduleEnd.parse(e.memo))))
                .setNegativeButton(tr("Cancel","Anuluj"),null).setPositiveButton(tr("Save","Zapisz"),new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){try{store.save(e,false);list();}catch(Exception error){problem(error);}}}).show();
        }catch(Exception error){problem(error);}}});
        if(old!=null)button(l,tr("Remove schedule…","Usuń zlecenie…"),"schedule-remove",new View.OnClickListener(){public void onClick(View v){new PlusTheme.Alert(ScheduledActivity.this).setTitle(tr("Remove this schedule?","Usunąć to zlecenie?"))
            .setMessage(tr("Transactions already entered stay in the budget.","Już wpisane transakcje pozostaną w budżecie."))
            .setNegativeButton(tr("Cancel","Anuluj"),null).setPositiveButton(tr("Remove","Usuń"),new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){try{store.save(e,true);list();}catch(Exception error){problem(error);}}}).show();}});
        button(l,tr("Cancel","Anuluj"),"schedule-cancel",new View.OnClickListener(){public void onClick(View v){list();}});l.setFocusableInTouchMode(true);l.requestFocus();
    }

    /** "Ends 15 Apr 2027 · last 15 Apr 2027 · 5 left" for the list, the editor and the confirmation. */
    String endSummary(String date,String frequency,int twiceDay,String end){
        int left=ScheduleEnd.remaining(date,frequency,twiceDay,end);
        String last=ScheduleEnd.last(date,frequency,twiceDay,end);
        String text=tr("Ends ","Koniec ")+day(end);
        if(last!=null&&!last.equals(end))text+=tr(" · last "," · ostatnie ")+day(last);
        if(left>=0)text+=" · "+(left==0?tr("ended","zakończone"):tr(left+" left","zostało "+left));
        if(left==1&&!"Once".equals(frequency))text+=tr(". Will be saved as Once.",". Zapisze się jako Jednorazowo.");
        return text;
    }

    /** Optional end date with a live summary under it. */
    Day endField(LinearLayout l,final ScheduledStore.Entry e,final Day date,final Often frequency){
        final Day end=day(l,tr("End date (optional)","Data końca (opcjonalnie)"),"schedule-end",ScheduleEnd.parse(e.memo),tr("No end","Bez końca"));
        final TextView summary=new TextView(this);summary.setTextSize(13);summary.setTextColor(MUTED);PlusUi.id(summary, "schedule-end-summary");
        final Runnable refresh=()->{
            summary.setText(end.iso.isEmpty()?"":endSummary(date.iso,ScheduledStore.FREQUENCIES[frequency.at],e.twiceDay,end.iso));
            summary.setVisibility(end.iso.isEmpty()?View.GONE:View.VISIBLE);
        };
        l.addView(summary);
        end.changed=refresh;date.changed=refresh;frequency.changed=refresh;
        refresh.run();
        return end;
    }
}
