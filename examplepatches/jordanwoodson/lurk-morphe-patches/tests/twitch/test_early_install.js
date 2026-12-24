'use strict';
// The compiled chat replaces React hooks. It must do so while its script loads: done after a component's first render,
// the component's hooks change and React fails the stream page. The queued configure() call may come at any time after.
const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict');
const {createReactHarness}=require('./react_harness');
const HOOKS=[['theatreStore','useTheatreChatStore'],['store','useChatStore'],['store','useChatSelector'],['chatData','useChatData'],['stage','useClassicStagePresentation']];

function start(proxy,answer) {
    const {React}=createReactHarness({getRoots:()=>[]}), calls=[], logs=[];
    const feed={getLurkChatData:raw=>{
        const request=JSON.parse(raw);calls.push(request.op);
        if(request.op==='contract')return answer===undefined ? contract : answer();
        return JSON.stringify(request.op==='config' ? {version:1,timestamps:true} : {});
    }};
    const modules={react:React,native:{NativeModules:{TwitchRNFeedSettings:feed}},row:{ChatMessageRow:{type:()=>null}},body:{MessageBody:()=>null},
        time:{TimestampPart:()=>null,formatTimestamp:()=>''},store:{useChatStore:()=>{},useChatSelector:()=>{}},
        metrics:{ChatTextMetricsContext:{},ChatFontScaleContext:{}},badges:{badgeKey:(s,v)=>s+'/'+v},stage:{useClassicStagePresentation:()=>{}},
        split:{resolveColumnSplit:()=>{}},theatreStore:{useTheatreChatStore:()=>{}},overlayHost:{OneChatOverlayHost:()=>null},
        classicColumn:{ClassicChatColumn:()=>null},columnHeader:{ChatColumnHeader:()=>null},chatArea:{ChatArea:()=>null},
        chatData:{useChatData:()=>null},completion:{createEmoteProvider:()=>null},info:{ChannelMetadata:()=>null}};
    const contract=JSON.stringify(Object.fromEntries(Object.keys(modules).map(key=>[key,key])));
    const hooks=()=>HOOKS.map(([owner,name])=>modules[owner][name]);
    const global={console:{log:line=>logs.push(line)},__r:id=>modules[id],RN$registerCallableModule:()=>{},setTimeout:()=>1,clearTimeout:()=>{}};
    global.globalThis=global;
    if(proxy)global.nativeModuleProxy={TwitchRNFeedSettings:feed};
    const stock=hooks();
    vm.runInNewContext(fs.readFileSync(process.argv[2],'utf8'),global);
    return {stock,hooks,calls,logs,contract,chat:global.LurkTwitchChat};
}

const early=start(true), loaded=early.hooks();
loaded.forEach((hook,i)=>assert.notEqual(hook,early.stock[i],HOOKS[i][1]+' is not in place when the script has loaded'));
assert.equal(early.calls[0],'contract');
early.chat.configure(early.contract);early.chat.invalidate();early.chat.configure(early.contract);
early.hooks().forEach((hook,i)=>assert.equal(hook,loaded[i],HOOKS[i][1]+' changed after the script had loaded'));
assert.equal(early.logs.filter(line=>line.includes('chat consumers installed')).length,1);

// Without native modules at that point, or with an answer it can't use, the queued call still installs it.
for(const late of [start(false),start(true,()=>'{}'),start(true,()=>{throw Error('closed');})]) {
    late.hooks().forEach((hook,i)=>assert.equal(hook,late.stock[i],HOOKS[i][1]+' replaced without a contract'));
    late.chat.configure(late.contract);
    late.hooks().forEach((hook,i)=>assert.notEqual(hook,late.stock[i],HOOKS[i][1]+' not replaced by the queued call'));
}
console.log('PASS chat hooks are replaced while the script loads and never again');
