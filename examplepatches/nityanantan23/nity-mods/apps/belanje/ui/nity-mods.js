(function (g) {
  'use strict';
  if (g.__NITY_MODS_2__) return g.__NITY_MODS_2__;
  var R = g.__r(70), N = g.__r(1), Theme = g.__r(1691);
  if (!R.createElement && R.default) R = R.default;
  var h = R.createElement;
  var config = {uri:null, includeReminder:true, reminderControls:true, billControls:true, premiumFlags:true,features:{qrStorage:false,reminder:false,bill:false,personal:false,business:false,limits:false}};
  var listeners = new Set();
  function notify(next) {
    if (next) Object.assign(config, next);
    listeners.forEach(function (fn) { fn(); });
  }
  function subscribe(fn) { listeners.add(fn); return function () { listeners.delete(fn); }; }
  function bridge(op, values) {
    return N.Share.share({title:'NITY_MODS_V2', message:JSON.stringify({op:op, values:values || {}})})
      .then(function (result) {
        if (result && result.nityState) notify(JSON.parse(result.nityState));
        return config;
      });
  }
  function useConfig() {
    var state = R.useState(0), set = state[1];
    R.useEffect(function () {
      var active = true;
      var unsub = subscribe(function () { if (active) set(function (x) { return x + 1; }); });
      var appState=N.AppState.addEventListener('change',function(value){if(value==='active')bridge('state').catch(function(){});});
      bridge('state').catch(function () {});
      return function () { active = false; unsub(); appState.remove(); };
    }, []);
    return config;
  }
  function colors() {
    var c = Theme.useColors();
    return {bg:c.bg || '#fff', card:c.card || c.surface || c.bg || '#fff', text:c.text || '#111',
      muted:c.muted || '#737373', border:c.border || '#e6e6e6', soft:c.input || c.surface || c.border || '#f3f3f3'};
  }
  function text(value, c, extra) {
    return h(N.Text, {style:Object.assign({color:c.text,fontSize:15,lineHeight:21},extra || {})}, value);
  }
  function button(label, onPress, c, primary) {
    return h(N.Pressable, {onPress:onPress, accessibilityRole:'button', accessibilityLabel:label,
      style:function (s) { return {minHeight:48,paddingHorizontal:18,paddingVertical:12,borderRadius:16,
        borderWidth:primary?0:1,borderColor:c.border,backgroundColor:primary?c.text:c.card,
        opacity:s.pressed?0.65:1,alignItems:'center',justifyContent:'center',marginTop:10}; }},
      text(label,c,{fontWeight:'600',color:primary?c.bg:c.text}));
  }
  function qrIcon(c) {
    return h(N.View,{style:{width:46,height:46,borderRadius:14,backgroundColor:c.soft,padding:10,
      flexDirection:'row',flexWrap:'wrap',gap:3},accessibilityElementsHidden:true},
      [0,1,2,3].map(function (i) { return h(N.View,{key:i,style:{width:10,height:10,borderWidth:2,
        borderColor:c.text,borderRadius:2,opacity:i===3?0.45:1}}); }));
  }
  function row(title, subtitle, action, c, right) {
    var content = [h(N.View,{key:'text',style:{flex:1,paddingRight:12}},
      text(title,c,{fontWeight:'600',fontSize:16}),subtitle?text(subtitle,c,{color:c.muted,fontSize:13,lineHeight:18,marginTop:3}):null),
      right || text('›',c,{fontSize:27,color:c.muted})];
    var base={minHeight:66,paddingVertical:14,flexDirection:'row',alignItems:'center',borderBottomWidth:1,borderBottomColor:c.border,backgroundColor:c.card};
    return h(action?N.Pressable:N.View,{key:title,onPress:action,accessibilityRole:action?'button':undefined,
      style:action?function(s){return Object.assign({},base,{backgroundColor:s.pressed?c.soft:c.card});}:base},content);
  }
  function toggle(title, subtitle, key, c) {
    return row(title,subtitle,null,c,h(N.Switch,{accessibilityLabel:title,value:!!config[key],
      trackColor:{false:c.border,true:c.text},thumbColor:c.bg,
      onValueChange:function (value) {
        var change={};change[key]=value;
        bridge('settings',change).catch(function () { N.Alert.alert('Could not save','Please try again.'); });
      }}));
  }
  function QrPage(props) {
    var c=props.c, state=useConfig(), busy=R.useState(false), pending=busy[0], setBusy=busy[1];
    function upload() {
      if(pending)return;
      setBusy(true);
      bridge('upload').catch(function (e) { N.Alert.alert('Could not load QR',e.message || 'Choose another image.'); })
        .then(function () { setBusy(false); });
    }
    return h(N.View,null,
      text('Your payment QR',c,{fontWeight:'700',fontSize:23,lineHeight:30}),
      text('Store your existing bank or e-wallet DuitNow QR on this device.',c,{color:c.muted,marginTop:7}),
      h(N.View,{style:{backgroundColor:c.soft,borderRadius:24,padding:22,marginVertical:22,alignItems:'center',minHeight:210,justifyContent:'center'}},
        state.uri?h(N.Image,{source:{uri:state.uri},resizeMode:'contain',style:{width:'100%',height:230},accessibilityLabel:'Saved DuitNow QR'}):
          h(N.View,{style:{alignItems:'center',gap:12}},qrIcon(c),text('No QR saved yet',c,{color:c.muted}))),
      button(pending?'Opening gallery…':state.uri?'Change QR image':'Upload QR image',upload,c,true),
      state.uri?button('Remove saved QR',function () {
        N.Alert.alert('Remove saved QR?','You can upload another image at any time.',[
          {text:'Cancel',style:'cancel'}, {text:'Remove',style:'destructive',onPress:function () { bridge('remove').catch(function () {}); }}]);
      },c,false):null,
      text('Your QR stays on this device. Check that the preview belongs to the right recipient before sharing.',c,{fontSize:13,lineHeight:19,color:c.muted,marginTop:20}));
  }
  function Settings(props) {
    var c=props.c, page=props.page;useConfig();
    if(page==='qr')return h(QrPage,{c:c});
    if(page==='reminders')return h(N.View,null,
      text('Payment reminders',c,{fontSize:23,fontWeight:'700',marginBottom:14}),
      toggle('Show QR controls','Show the saved QR row in the reminder composer.','reminderControls',c),
      toggle('Include DuitNow QR','Attach the saved image when sharing a payment reminder.','includeReminder',c),
      row('Saved DuitNow QR',config.uri?'Saved on this device':'No image saved',function(){props.open('qr');},c));
    if(page==='bills')return h(N.View,null,
      text('Bill splits',c,{fontSize:23,fontWeight:'700',marginBottom:14}),
      toggle('Show QR controls','Add a saved QR shortcut inside the Bill Splits sheet.','billControls',c),
      row('Saved DuitNow QR',config.uri?'View or change your image':'Upload your bank or e-wallet QR',function(){props.open('qr');},c),
      text('The existing Share via WhatsApp action keeps its current behavior.',c,{color:c.muted,fontSize:13,marginTop:18}));
    if(page==='premium')return h(N.View,null,
      text('Local premium flags',c,{fontSize:23,fontWeight:'700',marginBottom:14}),
      toggle('Enable selected local overrides','Applies only to the premium and limit patches selected in Morphe.','premiumFlags',c),
      text('This changes local feature flags only. It does not create a subscription, alter purchase records, or increase server-enforced quotas.',c,{color:c.muted,fontSize:14,lineHeight:21,marginTop:18}));
    return h(N.View,null,text('Nity Mods',c,{fontSize:25,fontWeight:'700'}),
      text('Version 0.2.0 beta · Belanje 5.7.0 (151)',c,{color:c.muted,marginTop:8}),
      text('Saved DuitNow QR, inline reminder controls, a bill-split QR shortcut, and optional local feature flags.',c,{marginTop:20}),
      text('Third-party experimental patch. Phone testing is pending. Downloaded JavaScript updates are disabled so the embedded changes stay in place.',c,{color:c.muted,marginTop:20}));
  }
  function Manager(props) {
    var c=colors(), state=R.useState(props.initial || 'qr'), page=state[0], open=state[1];
    R.useEffect(function () { open(props.initial || 'qr'); },[props.initial]);
    return h(N.Modal,{visible:props.visible,animationType:'slide',presentationStyle:'fullScreen',onRequestClose:props.close},
      h(N.SafeAreaView,{style:{flex:1,backgroundColor:c.bg,paddingTop:N.Platform.OS==='android'?(N.StatusBar.currentHeight || 0):0}},
        h(N.View,{style:{height:58,paddingHorizontal:20,flexDirection:'row',alignItems:'center',borderBottomWidth:1,borderColor:c.border}},
          h(N.Pressable,{onPress:props.close,accessibilityRole:'button',style:{minWidth:64,minHeight:48,justifyContent:'center'}},text('Done',c,{fontSize:16})),
          h(N.View,{style:{flex:1,alignItems:'center',paddingRight:64}},text('Nity Mods',c,{fontWeight:'700',fontSize:18}))),
        h(N.ScrollView,{contentContainerStyle:{padding:20,paddingBottom:40}},h(Settings,{page:page,open:open,c:c}))));
  }
  function InlineQr(props) {
    var c=colors(), s=useConfig(), page=R.useState(null), modal=page[0], setModal=page[1];
    if(props.kind==='reminder'&&(!s.features.reminder||!s.reminderControls) || props.kind==='bill'&&(!s.features.bill||!s.billControls))return null;
    return h(N.View,{key:'nity-inline-'+props.kind,style:{marginVertical:12}},
      h(N.View,{style:{borderRadius:22,borderWidth:1,borderColor:c.border,padding:16,backgroundColor:c.card}},
        h(N.View,{style:{flexDirection:'row',alignItems:'center',gap:12}},
          s.uri?h(N.Image,{source:{uri:s.uri},resizeMode:'contain',style:{width:48,height:48,borderRadius:8},accessibilityLabel:'Saved DuitNow QR'}):qrIcon(c),
          h(N.View,{style:{flex:1}},text('DuitNow QR',c,{fontWeight:'600',fontSize:16}),
            h(N.Pressable,{onPress:function(){setModal('qr');},accessibilityRole:'button',style:{minHeight:48,justifyContent:'center'}},
              text(s.uri?'Manage saved QR':'Upload your payment QR',c,{color:c.muted,fontSize:13}))),
          props.kind==='reminder'?h(N.Switch,{accessibilityLabel:'Include DuitNow QR with reminder',value:!!s.uri&&s.includeReminder,disabled:!s.uri,
            trackColor:{false:c.border,true:c.text},thumbColor:c.bg,onValueChange:function(value){bridge('settings',{includeReminder:value});}}):
            h(N.Pressable,{onPress:function(){setModal('qr');},accessibilityRole:'button',style:{minHeight:48,justifyContent:'center'}},text('Manage',c,{fontWeight:'600',fontSize:14})))),
      modal?h(Manager,{visible:true,initial:modal,close:function(){setModal(null);}}):null);
  }
  function MoreSection() {
    var c=colors();useConfig();var page=R.useState(null), selected=page[0], set=page[1];
    return h(N.View,{key:'nity-mods-section',style:{marginBottom:26}},
      text('NITY MODS',c,{fontSize:12,fontWeight:'600',letterSpacing:1,color:c.muted,marginBottom:10}),
      h(N.View,{style:{borderRadius:24,paddingHorizontal:18,backgroundColor:c.card,borderWidth:1,borderColor:c.border}},
        config.features.qrStorage?row('DuitNow QR',config.uri?'Saved · view or change':'Store your payment QR',function(){set('qr');},c):null,
        config.features.reminder?row('Payment reminders','QR controls and attachment defaults',function(){set('reminders');},c):null,
        config.features.bill?row('Bill splits','QR shortcut and display settings',function(){set('bills');},c):null,
        config.features.personal||config.features.business||config.features.limits?row('Local premium flags',config.premiumFlags?'Enabled':'Disabled',function(){set('premium');},c):null,
        row('About Nity Mods','Version, compatibility and patch status',function(){set('about');},c)),
      selected?h(Manager,{visible:true,initial:selected,close:function(){set(null);}}):null);
  }
  function plain(node) {
    if(typeof node==='string')return node;
    if(!node || typeof node!=='object')return '';
    var children=Array.isArray(node)?node:node.props&&node.props.children;
    return Array.isArray(children)?children.map(plain).join(' '):plain(children);
  }
  // Work with React elements without calling another component's render function or hooks.
  function addBefore(tree, predicate, added) {
    var inserted=false;
    function walk(node) {
      if(!R.isValidElement(node))return node;
      var old=node.props.children;
      if(old==null)return node;
      var children=R.Children.toArray(old), next=[];
      children.forEach(function(child){
        if(!inserted&&predicate(child)){next.push(added);inserted=true;}
        next.push(walk(child));
      });
      return R.cloneElement(node,undefined,next);
    }
    var result=walk(tree);
    return {tree:result,inserted:inserted};
  }
  function reminder(tree) {
    var found=addBefore(tree,function(n){return R.isValidElement(n)&&typeof n.props.onPress==='function'&&
      (n.props.title || n.props.label) && /share|kongsi/i.test(String(n.props.title || n.props.label));},h(InlineQr,{kind:'reminder',key:'nity-reminder'}));
    if(found.inserted)return found.tree;
    // The exact supported composer puts the submit action in its seven-item content stack.
    return addBefore(tree,function(n){return R.isValidElement(n)&&n.props.loading!==undefined&&typeof n.props.onPress==='function';},h(InlineQr,{kind:'reminder',key:'nity-reminder'})).tree;
  }
  function bill(tree) {
    return addBefore(tree,function(n){return R.isValidElement(n)&&
      (n.type===N.FlatList || n.props.contentContainerStyle && n.props.showsVerticalScrollIndicator!==undefined || n.props.data && typeof n.props.renderItem==='function');},h(InlineQr,{kind:'bill',key:'nity-bill'})).tree;
  }
  function more(tree) {
    return addBefore(tree,function(n){return /^(EVERYDAY|Everyday|HARIAN|Harian)$/.test(plain(n).trim());},h(MoreSection,{key:'nity-more'})).tree;
  }
  function premium(plan) {
    R.useSyncExternalStore(subscribe,function(){return String(config.premiumFlags)+':'+config.features.personal+':'+config.features.business;},function(){return 'false:false:false';});
    if(!config.premiumFlags || typeof plan!=='string')return plan;
    var personal=config.features.personal || plan==='personal' || plan==='both';
    var business=config.features.business || plan==='business' || plan==='both';
    return personal&&business?'both':personal?'personal':business?'business':plan;
  }
  function limit(value) {
    var enabled=R.useSyncExternalStore(subscribe,function(){return config.premiumFlags&&config.features.limits;},function(){return false;});
    if(!enabled||!value||typeof value!=='object')return value;
    return Object.assign({},value,{blocked:false,limit:null,message:null});
  }
  g.__NITY_MODS_2__={limit:limit,more:more,reminder:reminder,bill:bill,premium:premium,bridge:bridge,config:config,
    _test:{addBefore:addBefore,plain:plain,notify:notify,MoreSection:MoreSection,InlineQr:InlineQr,Manager:Manager}};
  bridge('state').catch(function(){});
  return g.__NITY_MODS_2__;
})(globalThis)
