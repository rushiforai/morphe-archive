// Fake PDGA scoring server: made-up event, two layouts, live messages over a Pusher-compatible websocket.
const http=require('http'),{WebSocketServer}=require('ws')
const TID=99999, FORMAT=process.env.FORMAT||'S', LEAGUE=process.env.LEAGUE==='1'
const NOTES={1:'OB: Road on the left and everything past it. Inside the fenced playground is OB.',3:'Mandatory: Pass the big oak on the RIGHT. Missed mando goes to the drop zone, 1 stroke penalty.\n\nHazard: The creek bed is a hazard. No penalty relief, play it where it lies, add 1 throw.',7:'Island hole. If you do not land inbounds, re-tee or proceed to the drop zone with a 1 stroke penalty. OB is marked with white string and painted lines. The bridge is in bounds. Discs suspended above OB in the netting are OB. If the disc is not found in the water with reasonable evidence, treat it as OB. Spotters use a green flag for safe and a red flag for OB.'}
const mk=(id,title,par4,len,notes,extra)=>({id,title,par:54+par4.length,notes,course:{id:1,simple_title:'Test Park',length:{value:18*len,units:'Feet'}},holes:Array.from({length:18},(_,i)=>({ordinal:i+1,title:String(i+1),par:par4.includes(i+1)?4:3,length:len+i*11,units:'Feet',notes:(NOTES[i+1]||'')+((extra&&extra[i+1])||'')||null,tee:id===1?'Long':'Short',target:i%2?'B':'A'}))})
const layouts=[mk(1,'Gold',[3,7,12],310,'All paved roads are OB.'),mk(2,'White',[7],240,'All paved roads are OB.',{5:'MA3 only: tee from the short pad.'})]
// League weeks 2 and 3 are played on nine holes.
if(LEAGUE)for(const l of[layouts[0],layouts[1]])layouts.push({...l,id:l.id+2,title:l.title+' Nine',par:l.holes.slice(0,9).reduce((n,h)=>n+h.par,0),holes:l.holes.slice(0,9)})
const day=n=>new Date(Date.now()+n*864e5).toISOString().slice(0,10)
const P=[[101,'Theodore','Tester','MPO',1],[102,'Ann','Example','MPO',1],[103,'Christopher','Sample','MA3',2],[104,'Ann','Mock','MA3',2]]
const rounds=l=>{if(LEAGUE){const r=[-7,0,7].map((d,i)=>({index:i+1,ordinal:i+1,title:'Week '+(i+1),date:day(d),layout:{id:i?l+2:l},score:i?null:58,rating:null}));return{all:r,remaining:r.slice(1),completed:r.slice(0,1)}}
const r=[{index:1,ordinal:1,title:'Round 1',layout:{id:l},score:null,rating:null}];return{all:r,remaining:r,completed:[]}}
if(LEAGUE)P.push([105,'Lee','Walkup','MA3',2])
const toPlayer=([id,f,l,d,lay],i)=>({id,name:{first:f,last:l,labels:{full:f+' '+l,detailed:l+', '+f}},division:{code:d,name:d,title:d},team:FORMAT==='S'?null:(i>>1)+1,team_name:null,pdga:{number:id},rounds:rounds(lay),groups:[],prize:{posted:false},place:{string:''},checked_in:true})
const players=P.map(toPlayer)
const tournament={id:TID,TournID:TID,title:'Fake Test Open',league:LEAGUE?1:0,divisions:[{id:1,code:'MPO',title:'MPO'},{id:2,code:'MA3',title:'MA3'}],full_stats:false,scoring_format:FORMAT,player_grouping:null,require_checkin:0,end_date:new Date(Date.now()+864e5).toISOString().slice(0,10),director:{name:{first:'Dee',last:'Rector',labels:{full:'Dee Rector'}}},contact:{phone:'555-0100'},layouts}
let messages=[{id:1,type:{id:'I'},message:'Welcome! Lunch is at the pavilion.',created_at:'2026-12-25 15:05:00'}]
// Scores on the other scorekeeper's card, by player ID and hole key.
const otherCard=new Map(), OTHER_ID=4999
let cards=[],nextId=5000,down=false; const log=[]; const socks=new Set()
const lr=id=>{const p=players.find(p=>p.id===id);return{ResultID:id,FirstName:p.name.first,LastName:p.name.last,Team:p.team,TeamName:null}}
const send=(event,data,channel=/tournament/)=>{for(const s of socks)for(const c of s.channels||[])if(channel.test(c))s.send(JSON.stringify({event,channel:c,data:JSON.stringify(data)}))}
const server=http.createServer((q,r)=>{let b='';q.on('data',d=>b+=d);q.on('end',()=>{
 const cors={'Access-Control-Allow-Origin':q.headers.origin||'*','Access-Control-Allow-Headers':q.headers['access-control-request-headers']||'*','Access-Control-Allow-Methods':'*','Access-Control-Allow-Private-Network':'true'}
 if(q.method==='OPTIONS'){r.writeHead(204,{...cors,'Access-Control-Allow-Methods':'GET,POST,PUT,DELETE'});return r.end()}
 const u=q.url.split('?')[0], j=b?JSON.parse(b):null, ok=d=>{r.writeHead(200,{...cors,'content-type':'application/json'});r.end(JSON.stringify({data:d}))}
 let m
 if(u==='/ctl/log'){return ok(log.splice(0))} if(u==='/ctl/cards')return ok(cards)
 if(u==='/ctl/down'){down=j.down;return ok(1)}
 if(u==='/ctl/message'){const x={id:Math.floor(Date.now()/1000),type:{id:j.type},message:j.text,created_at:new Date().toISOString().slice(0,19).replace('T',' ')};messages.push(x);send('LiveScoring\\Events\\MessageCreated',{message:x});return ok([...socks].flatMap(s=>s.channels))}
 if(u==='/ctl/other'){const p=players.find(p=>p.name.first===j.player);if(!p)return ok('No such player');otherCard.set(p.id,{...otherCard.get(p.id),['H'+j.hole]:j.score});send('ScorecardScoresUpdatedEvent',{ScorecardID:OTHER_ID},/\.user\./);return ok([...otherCard])}
 if(down){return q.socket.destroy()}
 log.push(q.method+' '+u+(b?' '+b.slice(0,90):''))
 if(/throw-zones$/.test(u))return ok([])
 if(/tournaments\/\d+\/players$/.test(u)){if(q.method!=='POST')return ok(players)
  const row=[200+P.length,j.first_name,j.last_name,j.division_id===1?'MPO':'MA3',j.division_id];P.push(row);players.push(toPlayer(row,P.length-1));return ok({player:players.at(-1)})}
 if(/tournaments\/\d+\/messages$/.test(u))return ok(messages)
 if(/tournaments\/\d+$/.test(u))return ok(tournament)
 if(/players\/\d+\/scorecards$/.test(u))return ok(cards)
 if(m=u.match(/players\/(\d+)$/))return ok({...players.find(p=>p.id==m[1]),scorecards:cards,groups:LEAGUE?[[],[],[]]:[P.map(([id])=>({...lr(id),id,ResultRoundHistory:[{Round:1,TeeTime:'09:00:00',TeeStart:process.env.TEE||'1',CardNum:1}]}))]})
 if(/scorecards$/.test(u)&&q.method==='POST'){const c={...j,ScorecardID:nextId++,Scores:[]};cards.push(c);return ok(c)}
 if(m=u.match(/scorecards\/(\d+)\/(.+)$/)){const c=cards.find(c=>c.ScorecardID==m[1]);
  if(m[2]==='conflicts')return ok(c.Scores.flatMap(s=>{const id=s.LiveResult.ResultID,HoleConflicts=Object.entries(otherCard.get(id)||{}).filter(([k,v])=>s[k]&&s[k]!==v).map(([k,v])=>({HoleKey:k,HoleOrdinal:+k.slice(1),HoleLabel:k.slice(1),ConflictingScore:v}));return HoleConflicts.length?[{ScorecardID:OTHER_ID,ResultID:id,Volunteer:false,Scorekeeper:{ResultID:104,FirstName:'Dee',LastName:'Mock'},HoleConflicts}]:[]}))
  if(m[2]==='scorecard-players'){c.Scores=j.map((p,i)=>c.Scores.find(s=>s.LiveResult.ResultID===p.ResultID)||{ScoreID:nextId++,CardNum:i+1,LiveResult:lr(p.ResultID),LiveScoreThrows:[]});return ok(c.Scores)}
  if(m[2]==='scores'){j.forEach(s=>{const t=c.Scores.find(x=>x.ScoreID===s.ScoreID);Object.assign(t,s)});return ok(c.Scores)}
  if(m[2]==='submissions'){c.Submitted=true;return ok(c)}}
 r.writeHead(404,cors);r.end('{}')})})
new WebSocketServer({server}).on('connection',s=>{s.channels=[];socks.add(s);s.send(JSON.stringify({event:'pusher:connection_established',data:JSON.stringify({socket_id:'1.1',activity_timeout:30})}))
 s.on('message',d=>{const e=JSON.parse(d);if(e.event==='pusher:subscribe'){s.channels.push(e.data.channel);s.send(JSON.stringify({event:'pusher_internal:subscription_succeeded',channel:e.data.channel,data:'{}'}))}
 if(e.event==='pusher:ping')s.send(JSON.stringify({event:'pusher:pong',data:'{}'}))});s.on('close',()=>socks.delete(s))})
server.listen(8787,'127.0.0.1',()=>console.log('up'))
