const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict');
const code=fs.readFileSync(require('node:path').join(__dirname,'../patches/src/main/resources/nity-draw-runner.js'),'utf8');
let passed=0;
function fixture(){
 const f={count:8,clicks:0,closed:0,prize:false,title:'Golden Ticket',background:true,hidden:false,paid:false,now:1796700000000};
 const rect=()=>({width:100,height:100,top:100,bottom:200});
 const btn={getBoundingClientRect:rect,disabled:false,click:()=>f.clicks++};
 const egg={getBoundingClientRect:rect,closest:()=>btn};
 const close={getBoundingClientRect:rect,click:()=>{f.closed++;f.prize=false;}};
 const title={getBoundingClientRect:rect,get textContent(){return f.title;}};
 const ctx={location:{origin:'https://idgame.shopee.com.my',pathname:'/newluckybox/iframe/1c9d5a600704fee5'},Date:{now:()=>f.now},innerHeight:800,getComputedStyle:()=>({backgroundImage:f.background?'url(my-11134001-820l7-mvyrxq3phkp4e4.webp)':'none',visibility:'visible',display:'block'}),window:{},document:{visibilityState:'visible',body:{get innerText(){return `You have ${f.count} taps left today${f.paid?' Buy taps':''}`;}},querySelectorAll:q=>q==='*'?[egg]:q.includes('egg-box')?[egg]:q.includes('prize-image')?(f.prize?[egg]:[]):q.includes('voucher-popup')?(f.prize?[close]:[]):q.includes('S.MainText')?(f.prize?[title]:[]):[]}};
 f.ctx=ctx;f.btn=btn;f.run=(opts={})=>vm.runInNewContext(code.replace('__NITY_OPTIONS__',JSON.stringify({session:'a',draw:true,joined:true,...opts})),ctx);return f;
}
function test(name,fn){fn();passed++;console.log('PASS '+name);}
test('requires explicit joined campaign',()=>{let f=fixture();assert.equal(f.run({joined:false}).status,'campaign_not_confirmed');assert.equal(f.clicks,0);});
test('wrong host cannot dispatch',()=>{let f=fixture();f.ctx.location.origin='https://example.com';assert.equal(f.run().status,'unsupported_campaign');});
test('changed campaign artwork stops',()=>{let f=fixture();f.background=false;assert.equal(f.run().status,'campaign_changed');});
test('campaign expires after Malaysia 12 December',()=>{let f=fixture();f.now=1797091200000;assert.equal(f.run().status,'campaign_expired');});
test('hidden document stops',()=>{let f=fixture();f.ctx.document.visibilityState='hidden';assert.equal(f.run().status,'hidden');});
test('paid prompt stops',()=>{let f=fixture();f.paid=true;assert.equal(f.run().status,'needs_attention');});
test('zero free taps stops',()=>{let f=fixture();f.count=0;assert.equal(f.run().status,'free_taps_complete');assert.equal(f.clicks,0);});
test('only one dispatch until confirmed result',()=>{let f=fixture();assert.equal(f.run().action,'free_tap');assert.equal(f.run().status,'waiting_for_draw');assert.equal(f.clicks,1);});
test('counter decrease alone cannot replay',()=>{let f=fixture();f.run();f.count--;assert.equal(f.run().status,'waiting_for_draw');assert.equal(f.clicks,1);f.now+=12001;assert.equal(f.run().status,'result_missing');});
test('result without counter decrease stops',()=>{let f=fixture();f.run();f.prize=true;assert.equal(f.run().status,'unconfirmed_result');assert.equal(f.closed,0);});
test('confirmed prize permits next free tap',()=>{let f=fixture();f.run();f.count--;f.prize=true;assert.equal(f.run().reward,'Golden Ticket');assert.equal(f.closed,1);assert.equal(f.run().action,'free_tap');assert.equal(f.clicks,2);});
test('existing popup is preserved',()=>{let f=fixture();f.prize=true;assert.equal(f.run().status,'existing_reward_popup');assert.equal(f.closed,0);});
test('timeout does not retry a tap',()=>{let f=fixture();f.run();f.now+=12001;assert.equal(f.run().status,'unconfirmed_result');assert.equal(f.clicks,1);});
test('dry run does not click',()=>{let f=fixture();assert.equal(f.run({dryRun:true}).status,'planned');assert.equal(f.clicks,0);});
console.log(`${passed} draw checks passed`);
