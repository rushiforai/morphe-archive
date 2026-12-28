// Test only: sends all remote traffic to the fake server, or blocks it.
(function(){const H='http://127.0.0.1:8787/';
const map=u=>{const x=new URL(u,location.href);if(x.hostname==='localhost')return u;return /(^|\.)pdga\.com$/.test(x.hostname)?H+x.hostname+x.pathname+x.search:'http://127.0.0.1:1/blocked'}
const open=XMLHttpRequest.prototype.open;XMLHttpRequest.prototype.open=function(m,u,...r){return open.call(this,m,map(String(u)),...(r.length?r:[true]))}
const f=window.fetch;window.fetch=(u,o)=>f(typeof u==='string'?map(u):u,o);navigator.sendBeacon=()=>true
const W=window.WebSocket;window.WebSocket=function(u,p){return new W('ws://127.0.0.1:8787/')};Object.assign(window.WebSocket,{CONNECTING:0,OPEN:1,CLOSING:2,CLOSED:3})
if(!localStorage.getItem('access')){localStorage.setItem('access',JSON.stringify({accessToken:'x',tournId:99999,expires:Date.now()/1000+5*86400}));localStorage.setItem('user',JSON.stringify({id:101}))}
})()
