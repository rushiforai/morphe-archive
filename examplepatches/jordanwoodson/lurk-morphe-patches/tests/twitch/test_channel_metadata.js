'use strict';
// Compact stream info in the React Native theatre (issue 114): the elements Twitch 32.5.0's ChannelMetadata returns,
// before and after chat.js rearranges them.
const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict');
const e=(type,props,...children)=>({type,props:{...props,...(children.length?{children:children.length===1?children[0]:children}:{})}});
const React={Fragment:Symbol('Fragment'),createElement:e,cloneElement:(x,p)=>({...x,props:{...x.props,...p}}),isValidElement:x=>!!(x&&x.props),
 createContext:value=>({value}),memo:type=>({type}),useContext:c=>c.value,useMemo:f=>f(),useRef:v=>({current:v}),useState:v=>[v,()=>{}],useEffect:()=>{},useLayoutEffect:()=>{}};
let config={},change=x=>x,seen;
// Twitch's tree: a collapsible part (header row, tags, labels), the guests' bar, and the row that always shows.
function ChannelMetadata(p) {
 seen=p;
 const header=e('View',{style:'headerRow',children:[e('View',{'aria-hidden':true}),e('View',{style:'headerText',children:[
  e('View',{testID:'nameRow'}),e('View',{testID:'titleRow'}),p.category===null?null:e('Text',{testID:'stream-category',children:'Just Chatting'})]})]});
 const row=p.actions==null&&!p.showExtensionsIcon?null:e('View',{testID:'channel-metadata-persistent-row',children:[
  p.showExtensionsIcon?e('Icon',{testID:'extensions'}):null,
  p.actions==null?null:e('View',{testID:'channel-metadata-actions',style:['actionsRow',{gap:5}],children:p.actions})]});
 return change(e('View',{testID:'channel-metadata',children:[
  e('Transition',{testID:'channel-metadata-collapsible',expanded:!p.collapsed,children:e('View',{style:'collapsible',children:[header,e('Tags',{testID:'tags'}),p.labels||null]})}),
  p.guests?e('Guests',{}):null,row]}));
}
const nothing=()=>null;
const modules={react:React,native:{View:'View',Text:'Text',StyleSheet:{flatten:s=>s},NativeModules:{TwitchRNFeedSettings:{getLurkChatData:()=>JSON.stringify(config)}}},
 row:{ChatMessageRow:{type:nothing}},body:{MessageBody:nothing},time:{TimestampPart:nothing,formatTimestamp:nothing},store:{useChatStore:nothing,useChatSelector:nothing},
 metrics:{},badges:{badgeKey:nothing},stage:{useClassicStagePresentation:nothing},split:{resolveColumnSplit:nothing},overlayHost:{OneChatOverlayHost:nothing},
 theatreStore:{useTheatreChatStore:nothing},classicColumn:{ClassicChatColumn:nothing},columnHeader:{ChatColumnHeader:nothing},chatArea:{ChatArea:nothing},chatData:{useChatData:nothing},
 completion:{createEmoteProvider:nothing},info:{ChannelMetadata}};
const g={console,__r:id=>modules[id],RN$registerCallableModule:()=>{},setTimeout:()=>1,clearTimeout:()=>{}};g.globalThis=g;
vm.runInNewContext(fs.readFileSync(process.argv[2],'utf8'),g);
const contract=JSON.stringify(Object.fromEntries(Object.keys(modules).map(k=>[k,k])));
const set=c=>{config={version:1,...c};g.LurkTwitchChat.invalidate();g.LurkTwitchChat.configure(contract);};
const same=(a,b,why)=>assert.equal(JSON.stringify(a),JSON.stringify(b),why);
// What a signed-in viewer has who doesn't follow, and the row's own props, which have to survive.
const buttons=[{kind:'follow',variant:'secondary',fullWidth:false},{kind:'gift',variant:'secondary',fullWidth:true},{kind:'subscribe',variant:'primary',fullWidth:true,iconOnly:false}];
const actions=e('SupportActionRow',{expanded:true,buttons,isFollowing:true,channelId:'1'});
const props={actions,showExtensionsIcon:true,isPortraitMetadata:false,collapsed:false,labels:e('Labels',{}),guests:true};
const parts=v=>{const [top,guests,row]=v.props.children,body=top.props.children,[header,tags,labels]=body.props.children;
 return {top,guests,row,header:header.props.children,text:header.props.children[1].props.children,tags,labels};};

set({compactInfo:true});
let v=parts(modules.info.ChannelMetadata(props));
assert.equal(v.header.length,4,'avatar, text, extensions and buttons share a row');
assert.equal(v.header[2].props.testID,'extensions');assert.equal(v.header[3].props.testID,'channel-metadata-actions');
assert.equal(v.row,null,'the row of their own is gone');
same(v.header[3].props.style,[['actionsRow',{gap:5}],{flex:0,maxWidth:'60%'}],'as wide as the buttons');
const moved=v.header[3].props.children;
assert.equal(moved.type,'SupportActionRow');assert.equal(moved.props.expanded,false);
same(moved.props.buttons,buttons.map(b=>({...b,fullWidth:false})),'every button, as wide as its text');
assert.equal(moved.props.isFollowing,true);assert.equal(moved.props.channelId,'1');
assert.equal(buttons[1].fullWidth,true,"Twitch's own list is untouched");assert.equal(actions.props.expanded,true);
assert.ok(v.guests&&v.labels&&v.tags&&v.text[2],'guests, labels, tags and category stay');
assert.equal(v.top.props.expanded,true);

set({compactInfo:true,hideCategory:true});
v=parts(modules.info.ChannelMetadata(props));
assert.equal(v.text[2],null);assert.equal(v.tags,null);assert.ok(v.text[0]&&v.text[1]&&v.labels&&v.guests,'name, title, labels and guests stay');
v=parts(modules.info.ChannelMetadata({...props,category:null}));assert.equal(v.text[2],null);assert.equal(v.header.length,4);
v=parts(modules.info.ChannelMetadata({...props,actions:null,showExtensionsIcon:false}));
assert.equal(v.row,null);assert.equal(v.header.length,2,'nothing to move');assert.equal(v.tags,null);
v=parts(modules.info.ChannelMetadata({...props,showExtensionsIcon:false}));assert.equal(v.header[2],null);assert.equal(v.header[3].props.testID,'channel-metadata-actions');
v=parts(modules.info.ChannelMetadata({...props,actions:null}));assert.equal(v.row.props.testID,'channel-metadata-persistent-row','extensions alone keep their row');

// Upright, folded away and switched off, the bar is Twitch's, and so are the props it is drawn from.
for(const extra of [{isPortraitMetadata:true},{collapsed:true}]) {
 const p={...props,...extra};same(modules.info.ChannelMetadata(p),ChannelMetadata(p),JSON.stringify(extra));
 modules.info.ChannelMetadata(p);assert.equal(seen,p);
}
set({timestamps:true,hideCategory:true});same(modules.info.ChannelMetadata(props),ChannelMetadata(props),'off');
// A bar that Twitch builds differently stays whole.
set({compactInfo:true,hideCategory:true});
for(const other of [x=>null,x=>e('View',{testID:'other',children:x.props.children}),x=>e('View',{...x.props,children:x.props.children.slice(0,2)}),
 x=>e('View',{...x.props,children:[e('View',{}),x.props.children[1],x.props.children[2]]}),
 x=>e('View',{...x.props,children:[e('Transition',{testID:'channel-metadata-collapsible',children:null}),x.props.children[1],x.props.children[2]]})]) {
 change=other;const out=modules.info.ChannelMetadata(props);assert.equal(seen,props);same(out,ChannelMetadata(props),'other shape');
}
change=x=>x;
v=parts(modules.info.ChannelMetadata({...props,actions:e('Other',{})}));assert.equal(v.header[3].props.children.type,'Other','unknown buttons move as they are');
set({});assert.equal(modules.info.ChannelMetadata,ChannelMetadata,'all off restores the original export');
console.log('Compact stream info in the RN theatre: buttons beside the title, category and tags, upright, folded, off and other shapes PASS');
