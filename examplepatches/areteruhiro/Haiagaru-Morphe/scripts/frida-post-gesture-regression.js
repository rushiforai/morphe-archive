/* Disposable native posting editor gesture regression. Never submits a post. */
Java.perform(function () {
    const app = Java.use('android.app.ActivityThread').currentApplication();
    const pkg = String(app.getPackageName());
    if (!/^app\.haiagaru\.verify\.bugfix(191|226|242)$/.test(pkg)) throw Error('Verification package required');
    Java.classFactory.loader = app.getClassLoader();
    const Guide = Java.use('app.morphe.extension.chmate.GestureGuide');
    const Edit = Java.use('android.widget.EditText');
    const Group = Java.use('android.view.ViewGroup');
    const Motion = Java.use('android.view.MotionEvent');
    const Rect = Java.use('android.graphics.Rect');
    const Clock = Java.use('android.os.SystemClock');
    const Intent = Java.use('android.content.Intent');
    const Uri = Java.use('android.net.Uri');
    function findActivity(name) {
        const thread = Java.use('android.app.ActivityThread').currentActivityThread();
        const records = Java.cast(thread.mActivities.value,Java.use('android.util.ArrayMap'));
        for (let i=0;i<records.size();i++) {
            const record=records.valueAt(i);
            const field=record.getClass().getDeclaredField('activity');
            field.setAccessible(true);
            const a=Java.cast(field.get(record),Java.use('android.app.Activity'));
            if (!a.isFinishing() && String(a.getClass().getName())===name) return a;
        }
        return null;
    }
    function check(result, label) {
        if (!result) throw Error(label);
        console.log('PASS ' + label);
    }
    function allViews(root, predicate, list) {
        if (predicate(root)) list.push(root);
        if (Group.class.isInstance(root)) {
            const group = Java.cast(root, Group);
            for (let i = 0; i < group.getChildCount(); i++) allViews(group.getChildAt(i), predicate, list);
        }
        return list;
    }
    const Layout = Java.use({'191':'o.qgExternalSyntheticLambda1','226':'o.TTVideoLandingPageActivity','242':'o.zzbfh'}[pkg.slice(-3)]);
    function gestureClass(view) {
        return Layout.class.isInstance(view)?Layout.class:null;
    }
    function event(down, when, action, screenX, screenY, layout) {
        const ev = Motion.obtain(down, when, action, screenX, screenY, 0);
        const pos = Java.array('int', [0,0]);
        layout.getLocationOnScreen(pos);
        ev.offsetLocation(-pos[0], -pos[1]);
        return ev;
    }
    Java.use('android.preference.PreferenceManager').getDefaultSharedPreferences(app).edit().putBoolean('gesture',true).commit();
    function openEditor(dialog, next) {
        Java.scheduleOnMainThread(function () {
            const intent = Intent.$new('android.intent.action.SENDTO', Uri.parse('https://bbs.eddibb.cc/test/read.cgi/liveedge/1999999926/'));
            intent.setClassName(pkg,'jp.syoboi.a2chMate.activity.ResEditActivity'+(dialog?'$Dialog':''));
            intent.addFlags(0x10000000);
            app.startActivity(intent);
        });
        setTimeout(function () { Java.perform(function () {
            Java.scheduleOnMainThread(function () {
                try {
                    const a = findActivity('jp.syoboi.a2chMate.activity.ResEditActivity'+(dialog?'$Dialog':''));
                    check(a!==null && String(a.getClass().getName()).includes('ResEditActivity'), 'native editor activity opened '+dialog);
                    const root = a.getWindow().getDecorView();
                    const fields = allViews(root, v => Edit.class.isInstance(v) && v.isShown() && v.getWidth()>0, []);
                    check(fields.length > 0, 'native editor has visible fields');
                    const body = Java.cast(fields.sort((a,b)=>b.getHeight()-a.getHeight())[0],Edit);
                    const layouts = allViews(root,v=>gestureClass(v)!==null&&v.isShown(),[]);
                    let layout = null;
                    for (let v = body.getParent(); v!==null && v.getClass; v=v.getParent()) {
                        if (gestureClass(v)!==null) {layout=v;break;}
                    }
                    if (!layout && layouts.length) layout=layouts[0];
                    const nativeLayout=layout!==null;
                    check(nativeLayout||dialog,'native gesture layout found in full-screen editor');
                    if(nativeLayout) {
                        const type=gestureClass(layout);
                        layout=Java.cast(layout,Java.use(String(type.getName())));
                        console.log('NATIVE_LAYOUT '+type.getName());
                    } else {
                        layout=root;
                        console.log('Native dialog has no gesture layout');
                    }
                    const bounds=Rect.$new();
                    check(body.getGlobalVisibleRect(bounds),'body bounds available');
                    const x=bounds.centerX(),y=bounds.centerY(), dx=Math.max(20,Math.min(180,bounds.width()/3));
                    body.requestFocus();
                    const t=Clock.uptimeMillis();
                    let ev=event(t,t,0,x,y,layout);
                    check(!Guide.editingTouch(layout,ev),'posting body does not suppress native gesture');
                    ev.recycle();
                    ev=event(t,t+80,2,x+dx,y,layout);
                    check(!Guide.editingTouch(layout,ev),'posting drag does not suppress native gesture');
                    ev.recycle();
                    if(nativeLayout) {
                    let interceptedMove=false;
                    for (const [action,offset,time] of [[0,0,0],[2,dx/3,40],[2,dx,80],[3,dx,120]]) {
                        ev=event(t+200,t+200+time,action,x+offset,y,layout);
                        const intercepted=layout.onInterceptTouchEvent(ev);
                        if(action===2 && intercepted)interceptedMove=true;
                        if(intercepted)layout.onTouchEvent(ev);
                        console.log('NATIVE_EVENT '+action+' intercepted='+intercepted);ev.recycle();
                    }
                    check(interceptedMove,'posting swipe intercepted by the native gesture layout');
                    }
                    // On a separate non-posting activity, the same protection is tested below.
                    a.finish();
                    setTimeout(next,900);
                } catch (err) { console.log('FAIL '+err.stack); }
            });
        }); },6500);
    }
    function testNonPosting() {
        Java.scheduleOnMainThread(function () {
            try {
                const a=findActivity('jp.syoboi.a2chMate.activity.HomeActivity');
                check(a!==null && !String(a.getClass().getName()).includes('ResEditActivity'), 'returned to non-posting screen');
                const layout=Java.use('android.widget.LinearLayout').$new(a);
                const search=Edit.$new(a);
                layout.addView(search);
                const content=Java.cast(a.findViewById(16908290),Group);
                content.addView(layout,Java.use('android.view.ViewGroup$LayoutParams').$new(-1,100));
                layout.post(Java.registerClass({name:'app.haiagaru.test.SearchProbe'+pkg.slice(-3),implements:[Java.use('java.lang.Runnable')],methods:{run:function(){
                    try {
                        const bounds=Rect.$new();
                        check(search.getGlobalVisibleRect(bounds),'non-posting input visible');
                        const t=Clock.uptimeMillis(),x=bounds.centerX(),y=bounds.centerY();
                        let ev=event(t,t,0,x,y,layout);
                        check(Guide.editingTouch(layout,ev),'non-posting input retains selection protection');ev.recycle();
                        ev=event(t,t+50,2,x+30,y,layout);
                        check(Guide.editingTouch(layout,ev),'search drag remains protected');ev.recycle();
                        content.removeView(layout);
                        console.log('POST_GESTURE_COMPLETE '+pkg);
                    } catch(err){console.log('FAIL '+err.stack);}
                }}}).$new());
            } catch(err){console.log('FAIL '+err.stack);}
        });
    }
    openEditor(false,function(){openEditor(true,testNonPosting);});
});
