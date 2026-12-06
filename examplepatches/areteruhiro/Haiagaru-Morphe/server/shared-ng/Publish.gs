/** Generate a full data-only snapshot after review; publish only this output. */
function exportReviewedSharedNg(){
 const lock=LockService.getScriptLock();lock.waitLock(15000);try{const data=ngExportReviewedLocked_();ngReviewedCachePut_(data);return data;}finally{lock.releaseLock();}
}
function ngExportReviewedLocked_(reviewedRows){
 if(!reviewedRows){const snapshot={};ngReviewPersonalLocked_(snapshot);reviewedRows=snapshot.rows;}
 const rows=reviewedRows,active=new Map(),ignored=new Set(ngIgnoredReporters_());
 for(const row of rows){if(ignored.has(row[1]))continue;const c=ngParsedInboxCondition_(row);if(!c)continue;const key=ngConditionKey_(c);active.set(row[1]+':'+key,{row,c,key});}
 const groups=new Map();for(const x of active.values())if(x.row[3]==='upsert'&&x.row[5]==='approved'){
  const key=x.key;if(!groups.has(key))groups.set(key,{id:key,board:ngFamilyBoard_(x.c.board),boardName:ngFamilyName_(x.c.board),kind:x.c.kind,value:x.c.value,period:"",regex:!!x.c.regex,flags:x.c.flags&~9,votes:0,revoked:false,minLevel:JSON.parse(x.row[8]).minLevel,minVotes:1,contributors:[]});const group=groups.get(key);group.votes++;group.contributors.push(ngPublicReporter_(x.row[1]));
 }
 const rules=Array.from(groups.values()).sort((a,b)=>a.id.localeCompare(b.id));for(const rule of rules)rule.contributors.sort();
 const revoked=JSON.parse(PropertiesService.getScriptProperties().getProperty('REVIEW_REVOKED_IDS')||'[]');for(const rule of rules)if(revoked.includes(rule.id))rule.revoked=true;
 const fingerprint=ngHash_(JSON.stringify(rules)),props=PropertiesService.getScriptProperties();
 let revision=Number(props.getProperty('EXPORT_REVISION')||0);if(props.getProperty('EXPORT_HASH')!==fingerprint){revision++;props.setProperty('EXPORT_HASH',fingerprint);props.setProperty('EXPORT_REVISION',String(revision));}
 return JSON.stringify({format:1,ok:true,revision,full:true,rules,nextOffset:null},null,2);
}
/** Optional time-trigger entry point. The fine-grained GitHub token stays in GAS properties. */
function publishReviewedSharedNg(){
 const props=PropertiesService.getScriptProperties(),token=props.getProperty('GITHUB_FEED_TOKEN');if(!token)throw Error('GITHUB_FEED_TOKEN is not configured');
 const repo=props.getProperty('GITHUB_FEED_REPO')||'areteruhiro/Haiagaru-Morphe',branch=props.getProperty('GITHUB_FEED_BRANCH')||'dev',path=props.getProperty('GITHUB_FEED_PATH')||'rules/shared-ng.json';
 if(!/^[A-Za-z0-9_.-]+\/[A-Za-z0-9_.-]+$/.test(repo)||!/^rules\/[A-Za-z0-9_.\/-]+\.json$/.test(path)||path.includes('..'))throw Error('Invalid GitHub destination');
 const content=ngReviewedFeedData_();
 const url='https://api.github.com/repos/'+repo+'/contents/'+path,headers={Authorization:'Bearer '+token,Accept:'application/vnd.github+json','X-GitHub-Api-Version':'2022-11-28'};
 const previous=UrlFetchApp.fetch(url+'?ref='+encodeURIComponent(branch),{headers,muteHttpExceptions:true});let sha;
 if(previous.getResponseCode()===200){
  const data=JSON.parse(previous.getContentText());sha=data.sha;
  if(!sha)throw Error('GitHub response has no blob SHA');
  if(data.content){
   if(Utilities.newBlob(Utilities.base64Decode(data.content)).getDataAsString('UTF-8')===content)return 'unchanged';
  }else if(ngGitBlobSha_(content)===sha)return 'unchanged';
 }
 else if(previous.getResponseCode()!==404)throw Error('GitHub read failed: '+previous.getResponseCode());
 // A concurrent review can replace the snapshot while the GitHub read is in progress.
 // Compare again before publishing, and let GitHub reject any concurrent write with a changed SHA.
 if(ngReviewedCacheGet_()!==content)return 'superseded';
 const payload={message:'chore: update reviewed shared NG feed [skip ci]',branch,content:Utilities.base64Encode(content,Utilities.Charset.UTF_8)};if(sha)payload.sha=sha;
 const response=UrlFetchApp.fetch(url,{method:'put',headers,contentType:'application/json',payload:JSON.stringify(payload),muteHttpExceptions:true});
 if(![200,201].includes(response.getResponseCode()))throw Error('GitHub publish failed: '+response.getResponseCode());return 'published';
}

/** The Contents API omits inline content for files larger than 1 MB. */
function ngGitBlobSha_(content){
 const size=Utilities.newBlob(content).getBytes().length;
 const digest=Utilities.computeDigest(Utilities.DigestAlgorithm.SHA_1,
  'blob '+size+'\u0000'+content,Utilities.Charset.UTF_8);
 return digest.map(byte=>(byte&255).toString(16).padStart(2,'0')).join('');
}

function installSharedNgReviewTrigger(){
 const functions=['reviewPersonalNg'];
 for(const trigger of ScriptApp.getProjectTriggers())if(functions.includes(trigger.getHandlerFunction()))ScriptApp.deleteTrigger(trigger);
 ScriptApp.newTrigger('reviewPersonalNg').timeBased().everyHours(1).create();
}

/** Publication is configured separately so review works before a GitHub credential exists. */
function installSharedNgPublishTrigger(){
 if(!PropertiesService.getScriptProperties().getProperty('GITHUB_FEED_TOKEN'))throw Error('GITHUB_FEED_TOKEN is not configured');
 for(const trigger of ScriptApp.getProjectTriggers())if(trigger.getHandlerFunction()==='publishReviewedSharedNg')ScriptApp.deleteTrigger(trigger);
 ScriptApp.newTrigger('publishReviewedSharedNg').timeBased().everyHours(1).create();
}

/** GAS cache entries are limited to 100KB; commit the chunk manifest last. */
function ngReviewedCacheGet_(){
 const cache=CacheService.getScriptCache(),raw=cache.get(ngReviewedCacheKey_());if(!raw)return null;
 try{const m=JSON.parse(raw);if(!Number.isInteger(m.count)||m.count<1||m.count>1000||!/^[a-f0-9]{64}$/.test(m.hash))return null;
  const keys=Array.from({length:m.count},(_,i)=>'reviewed-part:'+m.hash+':'+i),parts=cache.getAll?cache.getAll(keys):null;
  let data='';for(const key of keys){const part=parts?parts[key]:cache.get(key);if(part===null||part===undefined)return null;data+=part;}
  return ngHash_(data)===m.hash?data:null;
 }catch(invalid){return null;}
}
function ngReviewedCachePut_(data){
 const cache=CacheService.getScriptCache(),hash=ngHash_(data),parts={};let count=0;
 for(let start=0;start<data.length;){let end=Math.min(start+20000,data.length);const last=data.charCodeAt(end-1);if(end<data.length&&last>=0xd800&&last<=0xdbff)end--;
  if(count>=1000)return;parts['reviewed-part:'+hash+':'+count++]=data.slice(start,end);start=end;
 }
 if(cache.putAll)cache.putAll(parts,300);else for(const key of Object.keys(parts))cache.put(key,parts[key],300);
 if(count)cache.put(ngReviewedCacheKey_(),JSON.stringify({hash,count}),240);
}
/** One cold-cache builder; waiters reuse its committed snapshot instead of re-reviewing. */
function ngReviewedFeedData_(){
 let data=ngReviewedCacheGet_();if(data)return data;
 const lock=LockService.getScriptLock();
 if(!lock.tryLock(25000)){
  data=ngReviewedCacheGet_();if(data)return data;
  throw Error('共有NGの配信データを更新中です。しばらくしてから再同期してください。');
 }
 try{
  data=ngReviewedCacheGet_();
  if(!data){data=ngExportReviewedLocked_();ngReviewedCachePut_(data);}
  return data;
 }finally{lock.releaseLock();}
}
/** Anonymous reads expose only the same approved data as the optional GitHub feed. */
function reviewedSharedNgFeed(e){
 let data=ngReviewedFeedData_();
 // Older clients reject unknown kinds; expose the new kind only on explicit capability opt-in.
 const feed=JSON.parse(data),cap=e&&e.parameter||{};feed.rules=feed.rules.filter(r=>(cap.regex==='1'||!r.regex)&&(cap.matchModes==='1'||[0,16].includes((r.flags||0)&0x70))&&(cap.reporter==='1'||r.kind!=='reporter')&&(cap.globalIdentity==='1'||r.board!=='*'||!['id','wacchoi','prefix','suffix'].includes(r.kind)));if(cap.contributors!=='1')for(const rule of feed.rules)delete rule.contributors;data=JSON.stringify(feed);
 return ContentService.createTextOutput(data).setMimeType(ContentService.MimeType.JSON);
}
/** Read-only audit: never re-review, publish, change revision, or log personal values. */
function auditReviewedSharedNg(){
 const lock=LockService.getScriptLock();lock.waitLock(15000);
 try{return ngAuditReviewedLocked_();}catch(unavailable){const result={ok:false,readOnly:true,issues:{AUDIT_CONFIGURATION_OR_STORAGE_ERROR:1}};console.log(JSON.stringify(result));return result;}finally{lock.releaseLock();}
}
function ngAuditReviewedLocked_(){
 const book=SpreadsheetApp.openById(NG_CONFIG.spreadsheetId),sheet=book.getSheetByName('Inbox');
 const issues={},warnings={},states={},reasons={},kinds={},active=new Map(),ignored=new Set(ngIgnoredReporters_());
 function issue(code){issues[code]=(issues[code]||0)+1;}
 function warning(code){warnings[code]=(warnings[code]||0)+1;}
 const rows=sheet?ngAllPersonalRows_(book):[];if(!sheet)issue('INBOX_MISSING');
 for(const row of rows){
  if(ignored.has(row[1]))continue;
  if(ngEmptyInboxRow_(row))continue;
  try{
   const raw=JSON.parse(row[2]),c=ngInboxValidate_(Object.assign({},raw,{operationId:row[0],action:row[3]})).condition;
   if(typeof row[1]!=='string'||!row[1])throw Error('reporter');
   const key=ngConditionKey_(c);active.set(row[1]+':'+key,{row,c,key});
  }catch(invalid){if(row[5]==='rejected'&&row[6]==='invalid_inbox_row')warning('QUARANTINED_INBOX_ROW');else issue('INVALID_INBOX_ROW');}
 }
 const votes=new Map(),approved=new Map();
 for(const x of active.values())if(x.row[3]==='upsert')votes.set(x.key,(votes.get(x.key)||0)+1);
 const config=ngReviewConfig_(book),overrides=JSON.parse(PropertiesService.getScriptProperties().getProperty('REVIEW_OVERRIDES')||'{}');
 let waitingReview=0,withdrawn=0;
 for(const x of active.values()){
  const rawState=String(x.row[5]),state=['pending','approved','rejected','withdrawn'].includes(rawState)?rawState:'invalid_state',reason=String(x.row[6]);states[state]=(states[state]||0)+1;if(state==='invalid_state')issue('INVALID_REVIEW_STATE');
  // Only known reason codes reach logs; sheet text itself is untrusted/private.
  const reasonCode=['invalid_value','ineligible_keyword','disabled_personal_condition','unresolved_board','regular_expression_review','unsupported_native_match_mode','missing_board_scope','independent_reports','insufficient_reports','poster_name_review','unsupported_kind','dictionary_exception','no_dictionary_match','dictionary_and_reports','dictionary_waiting_reports','reporter_deleted','manual_review','scope_or_lifetime_review','awaiting_policy','basic_rules_passed','invalid_regular_expression','reporter_superseded'].includes(reason)?reason:'unrecognized_reason';reasons[reasonCode]=(reasons[reasonCode]||0)+1;
  kinds[x.c.kind]=(kinds[x.c.kind]||0)+1;
  if(x.row[3]==='delete'){withdrawn++;if(state!=='withdrawn')issue('WITHDRAWAL_NOT_REVIEWED');continue;}
  const policy=Object.assign({},config,(config.boards||{})[x.c.board]||{});
  const expected=overrides[x.key]||ngPolicy_(x.c,votes.get(x.key),policy);
  const identity=['id','wacchoi','prefix','suffix','reporter'].includes(x.c.kind);
  const unsafe=x.c.board==='unknown.invalid/unresolved'||!ngMatchModeSupported_(x.c)||!ngRegexValid_(x.c)||(x.c.kind==='reporter'&&x.c.board!=='edge/all');
  const expectedState=unsafe&&expected.state==='approved'?'pending':expected.state;
  if(state!==expectedState){waitingReview++;issue('REVIEW_STATE_MISMATCH');}
  if(state==='approved'){
   if(unsafe||expectedState!=='approved')issue('UNSAFE_APPROVAL');
   let decision;try{decision=JSON.parse(x.row[8]);}catch(invalid){issue('INVALID_DECISION');continue;}
   if(!Number.isInteger(decision.minLevel)||decision.minLevel<1||decision.minLevel>5)issue('INVALID_FILTER_LEVEL');
   approved.set(x.key,(approved.get(x.key)||0)+1);
  }
 }
 const cached=ngReviewedCacheGet_();let cachedPublished=null;
 if(cached)try{
  const feed=JSON.parse(cached),seen=new Set();cachedPublished=feed.rules.length;
  if(!feed.ok||!feed.full||!Array.isArray(feed.rules))throw Error('format');
  for(const rule of feed.rules){
   if(seen.has(rule.id))issue('DUPLICATE_FEED_CONDITION');seen.add(rule.id);
   if(rule.period!==''||rule.board!==ngFamilyBoard_(rule.board)||rule.minVotes!==1)issue('INVALID_PARENT_SCOPE_FEED');
   for(const key of ['reporter','operationId','sourceScope'])if(key in rule)issue('PRIVATE_METADATA_IN_FEED');
   if(rule.votes!==approved.get(rule.id))warning('CACHED_FEED_NEEDS_REFRESH');
  }
  if(seen.size!==approved.size)warning('CACHED_FEED_NEEDS_REFRESH');
 }catch(invalid){issue('INVALID_FEED_CACHE');}
 const probes=[
  ngFamilyBoard_('5ch/android')===ngFamilyBoard_('5ch/poverty'),
  ngFamilyBoard_('mercury.bbspink.com/erobbs')!==ngFamilyBoard_('5ch/android'),
  ngFamilyName_('jbbs.shitaraba.net/game/123')==='したらば掲示板',
  ngPolicy_({board:'5ch/all',kind:'keyword',value:'今すぐ死ね',period:'',flags:16},1).state==='approved',
  ngPolicy_({board:'5ch/all',kind:'keyword',value:'ordinary-neutral-audit日本語',period:'',flags:16},50).state==='approved',
  ngPolicy_({board:'5ch/all',kind:'id',value:'AuditId',period:'',flags:16},1).state==='approved',
  ngPolicy_({board:'unknown.invalid/unresolved',kind:'id',value:'AuditId',period:'',flags:16},50).state==='pending',
  ngPolicy_({board:'edge/all',kind:'keyword',value:'今すぐ死ね',period:'',flags:32,regex:true},50).state==='approved'
 ];if(probes.some(ok=>!ok))issue('POLICY_PROBE_FAILED');
 const result={ok:Object.keys(issues).length===0,readOnly:true,totalInboxRows:rows.length,latestReporterConditions:active.size,activeReporterConditions:Array.from(votes.values()).reduce((a,b)=>a+b,0),withdrawn,states,reasons,kinds,approvedConditions:approved.size,waitingReview,cachedPublished,issues,warnings,policyProbes:probes.length};
 console.log(JSON.stringify(result));return result;
}
