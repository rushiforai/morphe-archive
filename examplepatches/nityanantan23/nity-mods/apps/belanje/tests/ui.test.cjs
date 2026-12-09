const fs=require('fs'),vm=require('vm'),assert=require('node:assert/strict');
const isValidElement=x=>!!x&&typeof x==='object'&&x.$$element===true;
const R={
  createElement:(type,props,...children)=>({$$element:true,type,key:props&&props.key,props:{...props,children:children.length===1?children[0]:children}}),
  isValidElement,cloneElement:(node,props,...children)=>({...node,props:{...node.props,...props,children:children.length===1?children[0]:children}}),
  Children:{toArray:x=>(Array.isArray(x)?x:[x]).flat(Infinity).filter(x=>x!==null&&x!==undefined&&x!==false)},
  useSyncExternalStore:(sub,get)=>get(),useState:x=>[x,()=>{}],useEffect:()=>{}
};
const N={View:'View',Text:'Text',Pressable:'Pressable',Switch:'Switch',Image:'Image',Modal:'Modal',FlatList:'FlatList',ScrollView:'ScrollView',
  Share:{share:async()=>({nityState:JSON.stringify({premiumFlags:true})})},AppState:{addEventListener:()=>({remove(){}})},
  Platform:{OS:'android'},StatusBar:{currentHeight:24},Alert:{alert(){}}};
const context={Set,JSON,Object,globalThis:null};context.globalThis=context;
context.__r=id=>id===70?R:id===1?N:id===1691?{useColors:()=>({text:'#111',bg:'#fff',card:'#fff',muted:'#737373',border:'#eee'})}:assert.fail('Unexpected module '+id);
const api=vm.runInNewContext(fs.readFileSync(__dirname+'/../ui/nity-mods.js','utf8'),context);
const h=R.createElement;
function count(node,predicate){if(!isValidElement(node))return 0;return (predicate(node)?1:0)+R.Children.toArray(node.props.children).reduce((n,c)=>n+count(c,predicate),0);}
let more=h('Screen',{},h('Header',{},'More'),h('Card',{},'Ask Belanje'),h('Text',{},'EVERYDAY'),h('Grid',{},'Accounts'));
let result=api.more(more);
assert.equal(count(result,n=>n.type===api._test.MoreSection),1);
assert.equal(result.props.children[2].type,api._test.MoreSection);
let shareHandler=()=>42;
let reminder=h('Modal',{},h('Stack',{},h('TextInput',{value:'Existing message'}),h('Button',{title:'Share reminder',loading:false,onPress:shareHandler})));
result=api.reminder(reminder);assert.equal(count(result,n=>n.type===api._test.InlineQr),1);
assert.equal(count(result,n=>n.props.onPress===shareHandler),1);
let billHandler=()=>99;
let bills=h('BottomSheet',{},h('Text',{},'Bill Splits'),h('BottomSheetScrollView',{contentContainerStyle:{},showsVerticalScrollIndicator:false},h('Button',{title:'Share via WhatsApp',onPress:billHandler})));
result=api.bill(bills);assert.equal(count(result,n=>n.type===api._test.InlineQr),1);
assert.equal(count(result,n=>n.props.onPress===billHandler),1);
const allFeatures={qrStorage:true,reminder:true,bill:true,personal:true,business:true,limits:true};
const originalLimit={blocked:true,limit:3,currentCount:999,message:'Upgrade'};
for(let mask=0;mask<64;mask++){
  const keys=Object.keys(allFeatures),features=Object.fromEntries(keys.map((k,i)=>[k,!!(mask&(1<<i))]));
  api._test.notify({features,premiumFlags:true});
  for(const originalPlan of ['free','personal','business','both']){
    const personal=features.personal||originalPlan==='personal'||originalPlan==='both';
    const business=features.business||originalPlan==='business'||originalPlan==='both';
    assert.equal(api.premium(originalPlan),personal&&business?'both':personal?'personal':business?'business':originalPlan);
  }
  const limited=api.limit(originalLimit);
  assert.equal(limited.blocked,!features.limits);assert.equal(limited.limit,features.limits?null:3);
  assert.equal(limited.currentCount,999);
  const menus=api._test.plain(api._test.MoreSection());
  assert.equal(menus.includes('DuitNow QR'),features.qrStorage);
  assert.equal(menus.includes('Payment reminders'),features.reminder);
  assert.equal(menus.includes('Bill splits'),features.bill);
  assert.equal(menus.includes('Local premium flags'),features.personal||features.business||features.limits);
  assert.equal(api._test.InlineQr({kind:'reminder'})!==null,features.reminder);
  assert.equal(api._test.InlineQr({kind:'bill'})!==null,features.bill);
  api._test.notify({premiumFlags:false});
  assert.equal(api.premium('free'),'free');assert.equal(api.limit(originalLimit),originalLimit);
}
assert.equal(originalLimit.blocked,true);
assert.equal(api.more(null),null);assert.equal(api.reminder(null),null);assert.equal(api.bill(null),null);
console.log('PASS: all 64 feature selections, independent Personal/Business flags, caps and menu visibility;  More section placement, reminder controls, unchanged WhatsApp handler, local flags toggle, purchase data preserved, empty render handling.');
