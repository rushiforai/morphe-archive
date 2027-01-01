package app.morphe.extension.chmate;


import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.ref.WeakReference;
import java.util.concurrent.ConcurrentHashMap;

/** Version-pinned native binding adapters: never infer a posting target from draft text. */
public final class ThreadCommands {
    private static final String TAG = "haiagaru.thread.commands";
    private static final ConcurrentHashMap<String,WeakReference<Button>> SITE_IMAGE_BUTTONS=new ConcurrentHashMap<>();
    private ThreadCommands() {}
    private static Object field(Object object, String name) throws Exception {
        for (Class<?> type = object.getClass(); type != null; type = type.getSuperclass()) {
            try { Field f = type.getDeclaredField(name); f.setAccessible(true); return f.get(object); }
            catch (NoSuchFieldException ignored) { }
        }
        throw new NoSuchFieldException(name);
    }
    private static Object unwrap(Object value) throws Exception {
        for (Class<?> iface : value.getClass().getInterfaces()) for (Method m : iface.getMethods()) {
            if (m.getParameterTypes().length == 0 && (m.getName().equals("getValue") || m.getName().equals("e"))) {
                m.setAccessible(true); return m.invoke(value);
            }
        }
        throw new IllegalStateException("Unknown posting model wrapper");
    }
    public static void attach(Object fragment, View root) {
        GestureGuide.markPostEditor(root);
        PostMailInput.apply(root);
        root.post(() -> attachReady(fragment, root));
    }
    private static String postingUrl(Object target, boolean thread, String threadMethod, String boardMethod) throws Exception {
        return (String) target.getClass().getMethod(thread ? boardMethod : threadMethod).invoke(target);
    }
    private static void attachReady(Object fragment, View root) {
        PostMailInput.apply(root);
        try {
            if (root.findViewWithTag(TAG) != null) return;
            Object binding, model;
            String bodyName, nameName, targetName, modeName, urlMethod, boardUrlMethod;
            if (fragment.getClass().getName().equals("o.p9ExternalSyntheticLambda6")) {
                binding = field(fragment, "d"); model = field(fragment, "y");
                bodyName = "f"; nameName = "p"; targetName = "w"; modeName = "o"; urlMethod = "i";
                boardUrlMethod = "i";
            } else {
                boolean modern242;
                try {
                    Class.forName("jp.syoboi.a2chMate.feature.resedit.ResEditFragmentViewModel", false, fragment.getClass().getClassLoader());
                    modern242 = true;
                } catch (ClassNotFoundException ignored) { modern242 = false; }
                if (modern242) {
                    binding = field(fragment, "i"); model = unwrap(field(fragment, "y"));
                    bodyName = "b"; nameName = "n"; targetName = "T"; modeName = "x"; urlMethod = "A";
                    boardUrlMethod = "y";
                } else {
                    binding = field(fragment, "h"); model = unwrap(field(fragment, "u"));
                    bodyName = "a"; nameName = "l"; targetName = "P"; modeName = "r"; urlMethod = "G";
                    boardUrlMethod = "v";
                }
            }
            Object target = field(model, targetName);
            Object mode = field(model, modeName);
            if (!(mode instanceof Enum)) return;
            boolean thread = ((Enum<?>) mode).name().equals("Thread");
            // A new thread has no thread ID: the native thread URL is null.
            // Use the board URL for commands, per-board settings and authentication.
            String url = postingUrl(target, thread, urlMethod, boardUrlMethod);
            if(fragment.getClass().getName().equals("o.p9ExternalSyntheticLambda6")&&!thread)
                PostAutoReload191.editor(root,url);
            EditText body = (EditText) field(binding, bodyName);
            MaterialYouAppearance.posting(fragment,root,body,thread);
            GigaFilePosting.bindDraft(fragment,body);
            try{
                EditText title=(EditText)field(binding,versionTitleField(fragment));
                String version=body.getContext().getPackageManager().getPackageInfo(body.getContext().getPackageName(),0).versionName;
                String limitsBoard=(String)target.getClass().getMethod(boardUrlMethod).invoke(target);
                PostEditorLimits.bind(root,body,title,model,version,limitsBoard,thread);
            }catch(Exception unavailable){android.util.Log.w("Haiagaru","Posting-limit binding unavailable",unavailable);}
            ExternalBoardAuth.target(fragment, url, body);
            // 191's authentication target is a board URL even for replies. Handoff
            // must use its native thread permalink, or a reply becomes a new thread.
            String stockTarget = thread ? url : (String) target.getClass().getMethod(
                    fragment.getClass().getName().equals("o.p9ExternalSyntheticLambda6") ? "o" : urlMethod).invoke(target);
            if (!thread) {
                if ("0.8.10.242 dev".equals(RuntimeVersion.get(root.getContext())))
                    LegacyAutoReload.replyEditor242(root, stockTarget);
                EdgeDraftAutosave.bind(fragment, body, stockTarget);
            }
            BackgroundPostingUi.bind(fragment, model, thread ? null : stockTarget, body, stockTarget);
            if (!thread) FilterPosition.dismissPostingPopups(stockTarget, root);
            StockChmatePosting.target(fragment, stockTarget, body);
            EditText name = (EditText) field(binding, nameName);
            attachSiteImage(fragment,model,root,body,stockTarget);
            FutabaPostingPopup.bind(fragment, model, root, body, name,
                    (EditText) field(binding, versionTitleField(fragment)), stockTarget, thread);
            ThreadPostingNames.bind(name,stockTarget,thread);
            BeAutoLogout.editor(fragment, target, thread, url);
            PostingIpWarning.editor(fragment, model);
            // Commands belong only to thread creation, not ordinary replies.
            // Keep target registration above for external-board authentication.
            if (!thread||!FeatureSwitches.enabled("threadCommandsEnabled",true)) return;
            String profile = ThreadCommandRules.profile(url);
            // Insert alongside the body container, preserving its native listeners and layout params.
            View anchor = body;
            while (anchor.getParent() instanceof ViewGroup) {
                ViewGroup parent = (ViewGroup) anchor.getParent();
                if (parent instanceof LinearLayout && ((LinearLayout) parent).getOrientation() == LinearLayout.VERTICAL) {
                    Button button = new Button(root.getContext());
                    button.setTag(TAG); button.setText("コマンド（" + serviceName(profile) + "）");
                    button.setOnClickListener(v -> choose(body, name, profile, url, thread));
                    parent.addView(button, parent.indexOfChild(anchor), new LinearLayout.LayoutParams(-1, -2));
                    return;
                }
                anchor = parent;
            }
        } catch (Exception e) {
            android.util.Log.w("Haiagaru", "Thread command UI unavailable", e);
        }
    }
    private static String versionTitleField(Object fragment){
        return fragment.getClass().getName().equals("o.p9ExternalSyntheticLambda6")?"u":"q";
    }
    private static void attachSiteImage(Object fragment,Object model,View root,EditText body,String url){
        if(url==null||root.findViewWithTag("haiagaru.site.image")!=null
                ||root.findViewWithTag("haiagaru.site.web-post")!=null)return;
        final boolean animanch;
        final String target;
        final SiteBoardProtocol.Board officialReply;
        try {
            SiteBoardGateway gateway = SiteBoardGateway.get(root.getContext());
            target = gateway.attachmentTarget(url);
            int separator = target.indexOf(':');
            SiteBoardProtocol.Board board = gateway.boards.get(target.substring(0, separator));
            animanch = "animanch".equals(board.kind);
            officialReply = ExternalPostingDialog.replyTarget(gateway.originalUrl(url));
            if (TanukiProtocol.KIND.equals(board.kind) && officialReply == null) return;
        } catch (Exception otherBoard) { return; }
        if (officialReply != null) ExternalPostingDialog.bind(fragment, model, root, body, officialReply);
        View anchor=body;
        while(anchor.getParent() instanceof ViewGroup){ViewGroup parent=(ViewGroup)anchor.getParent();
            if(parent instanceof LinearLayout&&((LinearLayout)parent).getOrientation()==LinearLayout.VERTICAL){
                if (officialReply != null) {
                    boolean tanuki = TanukiProtocol.KIND.equals(officialReply.kind);
                    Button official = new Button(root.getContext());
                    official.setTag("haiagaru.site.web-post");
                    official.setText(tanuki ? ExternalPostingDialog.TANUKI_LABEL : ExternalPostingDialog.LABEL);
                    official.setOnClickListener(v -> ExternalPostingDialog.show(fragment));
                    parent.addView(official, parent.indexOfChild(anchor), new LinearLayout.LayoutParams(-1, -2));
                    if (tanuki) return;
                }
                Button button=new Button(root.getContext());button.setTag("haiagaru.site.image");button.setText(siteImageLabel(root.getContext(),target));SITE_IMAGE_BUTTONS.put(target,new WeakReference<>(button));
                button.setOnClickListener(v->root.getContext().startActivity(new android.content.Intent(root.getContext(),SitePostingImageActivity.class).putExtra("postingUrl",url)));
                parent.addView(button,parent.indexOfChild(anchor),new LinearLayout.LayoutParams(-1,-2));
                if(animanch){Button auth=new Button(root.getContext());auth.setTag("haiagaru.site.auth");auth.setText("あにまんの認証");auth.setOnClickListener(v->root.getContext().startActivity(new android.content.Intent(root.getContext(),SiteBoardSettingsActivity.class).putExtra("authenticateAnimanch",true)));parent.addView(auth,parent.indexOfChild(anchor),new LinearLayout.LayoutParams(-1,-2));}
                return;
            }anchor=parent;
        }
    }
    static void updateSiteAttachmentStatus(String target,String filename){
        WeakReference<Button> ref=SITE_IMAGE_BUTTONS.get(target);Button button=ref==null?null:ref.get();if(button==null){if(ref!=null)SITE_IMAGE_BUTTONS.remove(target,ref);return;}
        Runnable update=()->{if(button.isAttachedToWindow())button.setText(siteImageLabel(button.getContext(),target));};
        if(android.os.Looper.myLooper()==android.os.Looper.getMainLooper())update.run();else button.post(update);
    }
    private static String siteImageLabel(Context context,String target){
        String name="";try{name=SiteBoardGateway.get(context).attachmentName(target);}catch(Exception ignored){}
        return name.isEmpty()?"画像添付（追加掲示板）":"画像添付: "+name;
    }
    private static void choose(EditText body, String profile) {
        choose(body, null, profile, "", true);
    }
    private static String serviceName(String profile) {
        switch (profile) {
            case "5ch": return "5ch"; case "edge": return "エッヂ"; case "open2ch": return "おーぷん2ch";
            case "kenmo": return "オルグ板";
            case "shitaraba": return "したらば"; case "afternoontea": return "AfternoonTea"; default: return "カスタム";
        }
    }
    private static void choose(EditText body, EditText name, String profile, String url, boolean thread) {
        java.util.ArrayList<String> labels = new java.util.ArrayList<>();
        java.util.ArrayList<Integer> indices = new java.util.ArrayList<>();
        String[] all = ThreadCommandRules.labels(profile);
        for (int i = 0; i < all.length; i++) if (ThreadCommandRules.available(profile, i, thread)) { labels.add(all[i]); indices.add(i); }
        HaiagaruDialog.Builder chooser = new HaiagaruDialog.Builder(body.getContext()).setTitle((thread ? "スレ立て" : "レス") + "コマンド・" + serviceName(profile))
                .setItems(labels.toArray(new String[0]), (d, index) -> edit(body, name, profile, url, indices.get(index)))
                .setNeutralButton("仕様・使い方", (d, w) -> help(body.getContext(), profile))
                .setNegativeButton("閉じる", null);
        if (!ThreadCommandRules.settingsUrl(url).isEmpty())
            chooser.setPositiveButton("板設定を取得", (d, w) -> ThreadCommandSettings.show(body.getContext(), url));
        chooser.show();
    }
    private static void help(Context c, String profile) {
        String message;
        switch (profile) {
            case "5ch": message = "!extendは板設定BBS_USE_VIPQ2が2以上の場合に使用します。どんぐりの0は必要レベルで、編集できます。1/2は大砲可、3/4は不可。名前欄用は本文に入りません。!donguriは大砲不可のスレでも攻撃対象になる場合があります。\nhttps://donguri.wikiru.jp/?command"; break;
            case "edge": message = "!metadent:v: はレベル、vv: は識別文字列、vvv: は両方を表示。スレ立て本文用です。\nhttps://github.com/edginer/eddiner/blob/main/src/routes/bbs_cgi.rs"; break;
            case "kenmo": message = "スレ立て本文に入れてスレ設定を変更します。IDは日付、ワッチョイは毎週日曜日で切り替わります。!chidはスレ固有、!longid／!longslipは月内固定です。!ipはIPアドレスを公開します。!piyoはクッキー作成から72時間の段階表示です。!reauth:60の60は再認証の間隔（秒）、!max:1000の1000は最大レス数の編集用初期値です。必要な数値へ編集してください。\nhttps://kenmo.org/commands"; break;
            case "open2ch": message = "!jienはスレ立て本文用。!aku／!kaijoはスレ主・副主等のレス本文用で、対象レス番号を指定します。事前アク禁の引継ぎは本文コマンドではなくWebの次スレ作成フォームで行います。\nhttps://onj-shadowverse.game-info.wiki/d/%21aku\nhttps://w.atwiki.jp/openj3/pages/533.html"; break;
            case "shitaraba": message = "本文に入れる共通のスレ設定コマンドは確認できていません。管理画面の設定と本文コマンドは別です。自由入力はその板で公開された仕様を確認して使ってください。\nhttps://rentalbbs.shitaraba.com/rule/help/"; break;
            case "afternoontea": message = "共通の本文コマンド仕様は確認できていません。板のお知らせ・ローカルルールを確認してください。\nhttps://afternoontea.st/"; break;
            default: message = "自由入力は掲示板固有の仕様を確認して使ってください。";
        }
        android.widget.TextView view = new android.widget.TextView(c); view.setPadding(24, 16, 24, 16);
        view.setAutoLinkMask(android.text.util.Linkify.WEB_URLS); view.setText(message);
        view.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());
        android.widget.ScrollView scroll = new android.widget.ScrollView(c); scroll.addView(view);
        new HaiagaruDialog.Builder(c).setTitle("コマンドの仕様・注意").setView(scroll).setPositiveButton("閉じる", null).show();
    }
    private static HaiagaruDialog edit(EditText body, String profile, int index) {
        return edit(body, null, profile, "", index);
    }
    private static HaiagaruDialog edit(EditText body, EditText name, String profile, String url, int index) {
        Context c = body.getContext();
        SharedPreferences prefs = c.getSharedPreferences("haiagaru_thread_commands", 0);
        String legacyKey = profile + "." + index;
        String board = ThreadCommandRules.boardKey(url);
        String key = board.isEmpty() ? legacyKey : "board." + board + "." + index;
        boolean toName = ThreadCommandRules.nameCommand(profile, index);
        String initial = ThreadCommandRules.values(profile)[index];
        EditText input = new EditText(c);
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setSingleLine(false); input.setMinLines(3); input.setMaxLines(8);
        input.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        input.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_ENTER_ACTION);
        input.setText(ThreadCommandRules.editValue(initial, prefs.getString(key, prefs.getString(legacyKey, null))));
        HaiagaruDialog dialog = new HaiagaruDialog.Builder(c).setTitle("コマンドを編集して追加")
                .setMessage((toName ? "名前欄へ追加します。!donguriは大砲不可のスレでも攻撃対象になる場合があります。" : "本文の先頭に追加します。ワッチョイ候補は3行です。改行・同じコマンドの再追加ができます。")
                        + "編集内容は板・候補ごとに保存します。IP表示はIPが公開されます。板設定によっては使えません。" + (profile.equals("5ch") ? "!extendにはBBS_USE_VIPQ2=2以上が必要です。" : ""))
                .setView(input).setNegativeButton("キャンセル", null)
                .setNeutralButton("初期値", null).setPositiveButton(toName ? "名前欄に追加" : "本文に追加", null).create();
        dialog.setOnShowListener(d -> {
            dialog.getButton(-3).setOnClickListener(v -> input.setText(initial));
            dialog.getButton(-1).setOnClickListener(v -> {
                String command = ThreadCommandRules.normalize(input.getText().toString());
                if (command.isEmpty() || command.length() > 4096) {
                    input.setError("コマンドを入力してください（改行可・4096文字まで）"); return;
                }
                if (command.contains("{レス番号}")) { input.setError("{レス番号}を対象の数字に置き換えてください（例：!aku31）"); return; }
                if (toName && (name == null || command.contains("\n"))) { input.setError("名前欄が取得できないか、改行が含まれています"); return; }
                String draft = body.getText().toString();
                if (!toName && ThreadCommandRules.conflicts(draft, command)) {
                    input.setError("同系統のコマンドが本文にあります。本文で編集・削除してください"); return;
                }
                prefs.edit().putString(key, command).apply();
                if (toName) { name.getText().append((name.length() == 0 ? "" : " ") + command); name.setSelection(name.length()); }
                else { body.getText().insert(0, command + "\n"); body.setSelection(command.length() + 1); }
                dialog.dismiss();
            });
        });
        dialog.show();
        return dialog;
    }
}
