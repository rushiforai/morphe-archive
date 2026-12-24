"""Builds TelexLexiconData.java: build_lexicon.py <dir with vi.txt en.txt v74.txt train.vi> <output>"""
import re,sys,math,unicodedata as U,collections
D=sys.argv[1]
ON="ngh ng nh gh gi kh ph qu th tr ch b c d đ g h k l m n p r s t v x".split()
RIMES="""a ac ach ai am an ang anh ao ap at au ay ăc ăm ăn ăng ăp ăt âc âm ân âng âp ât âu ây e ec em en eng eo ep et ê êch êm ên ênh êp êt êu
i ich im in inh ip it iu ia iêc iêm iên iêng iêp iêt iêu y ych ynh yt yp yu yêm yên yêng yêt yêu o oc oi om on ong op ot oong ooc ô ôc ôi ôm ôn ông ôp ôt ơ ơi ơm ơn ơp ơt ơng
u uc ui um un ung up ut ua uôc uôi uôm uôn uông uôt ư ưc ưi ưm ưn ưng ưt ưu ưa ươc ươi ươm ươn ương ươp ươt ươu
oa oac oach oai oam oan oang oanh oao oap oat oay oăc oăm oăn oăng oăt oe oen oeo oet uâ uân uâng uât uây uê uêch uên uênh uêt uêu uy uya uych uynh uyt uyp uyu uyên uyêt uơ uau""".split()
QU="a ac ach ai an ang anh ao at au ay ăc ăm ăn ăng ăp ăt ân âng âp ât ây e en eo et ê ên ênh êch êt êu i ich in it iu y ych ynh yt yên yêt yêu yn ơ ơi ơn ơt ơng ơm ôc ăp".split()
V=set()
for o in ON+['']:
  for r in (QU if o=='qu' else RIMES):
    if o in('ngh','gh','k') and r[0] not in 'eêiy': continue
    if o in('ng','g','c') and r[0] in 'eêiy': continue
    if o=='gi' and r[0]=='i': r=r[1:]
    V.add(o+r)
V|={'gì'and'gi'}
TM={'\u0300':'f','\u0301':'s','\u0309':'r','\u0303':'x','\u0323':'j'}
def split(w):
  base='';tone=''
  for c in U.normalize('NFD',w):
    if c in TM:
      if tone: return None,None
      tone=TM[c]
    else: base+=c
  return U.normalize('NFC',base),tone
STOP=('c','ch','p','t')
def valid(w):
  b,t=split(w)
  if b not in V: return None
  if b.endswith(STOP) and len(b)>1 and b not in('ch',) and t not in('s','j'): return None
  return b,t
cnt=collections.defaultdict(collections.Counter)
for l in open(D+'/vi.txt',encoding='utf8'):
  p=l.split()
  if len(p)!=2: continue
  w=U.normalize('NFC',p[0].lower());n=int(p[1]);v=valid(w)
  if v: cnt[v][w]+=n
v74=[U.normalize('NFC',l.strip().lower()) for l in open(D+'/v74.txt',encoding='utf8')]
known=set(s for l in v74 for s in l.split())
for s in sorted(known):
  v=valid(s)
  if v: cnt[v][s]+=3
lex={}
for v,c in cnt.items():
  n=sum(c.values())
  if n<12: continue
  lex[c.most_common(1)[0][0]]=n
# Film subtitles overuse these compared with chat
for w,k in (('cô',.25),('cậu',.35),('ta',.3),('hắn',.3),('ngài',.2),('gã',.3),('ả',.2),('chúng',.6)):
  lex[w]=int(lex[w]*k)
tot=sum(lex.values())
en={}
for l in open(D+'/en.txt',encoding='utf8'):
  w,n=l.split();n=int(n)
  if re.fullmatch('[a-z]{2,}',w) and w not in lex and len(w)>2: en[w]=n
  if len(en)>=6000: break
et=sum(en.values())
for x in ('ok','oke','okay','zalo','facebook','messenger','tiktok','shopee','inbox','wifi','laptop','gmail','youtube','google'): en.setdefault(x,3000)
ws=sorted(lex.items(),key=lambda x:-x[1]); es=sorted(en.items(),key=lambda x:-x[1])
def q(n,t): return min(93,max(0,round(-math.log(n/t)*5)))
idx={w:i for i,(w,_) in enumerate(ws)}
# How much more likely a word is after the one before it than anywhere: counts from talks, mixed
# with the plain frequency, and at least DICT for two that make a word together.
MIX,OFF,DICT,TOP=0.5,0.6,1.6,14
two=collections.defaultdict(collections.Counter);START=len(ws)
for l in open(D+'/train.vi',encoding='utf8'):
  a=START
  for w in U.normalize('NFC',re.sub('&[^;]*;',' ',l)).lower().split():
    b=idx.get(w)
    if b is None:
      v=valid(w)
      if v: b=idx.get(cnt[v].most_common(1)[0][0]) if cnt[v] else None
    if b is not None: two[a][b]+=1;a=b
    elif w in '.!?…': a=START
    elif w not in ',"-()\'': a=None
  two.pop(None,None)
fol=collections.defaultdict(dict)
for a,c in two.items():
  n=sum(c.values())
  for b,k in c.items():
    if k<3: continue
    g=math.log(1+MIX*(k-OFF)/n/((1-MIX)*ws[b][1]/tot))
    if g>=1: fol[a][b]=g
for l in v74:
  s=l.split()
  for a,b in zip(s,s[1:]):
    if a in idx and b in idx: fol[idx[a]][idx[b]]=max(DICT,fol[idx[a]].get(idx[b],0))
def chunks(s):
  out=[];cur='';n=0
  for c in s:
    b=len(c.encode());
    if n+b>60000: out.append(cur);cur='';n=0
    cur+=c;n+=b
  return out+[cur]
esc=lambda s:''.join('\\'+c if c in '"\\' else c if ord(c)<127 else '\\u%04x'%ord(c) for c in s)
enc=lambda ws:''.join(w+' '+chr(33+q) for w,q in ws)
print(len(ws),'words',sum(map(len,fol.values())),'pairs')
# Per word, and last for the start of a sentence: how many, then each with its gain in fifths.
p=''.join(chr(0x100+len(fol[a]))+''.join(chr(0x100+b)+chr(33+min(5*TOP,round(5*g))) for b,g in sorted(fol[a].items())) for a in range(len(ws)+1))
def arr(n,s): return '    static final String[] %s = {\n%s    };\n'%(n,''.join('        "%s",\n'%esc(c) for c in chunks(s)))
open(sys.argv[2],'w').write('''package dev.jason.gboardpatches.extension.vietextras;

/**
 * Generated. Word costs: OpenSubtitles frequencies from github.com/hermitdave/FrequencyWords
 * (content CC BY-SA 4.0). Word pairs: Viet74K by Ho Ngoc Duc,
 * github.com/duyet/vietnamese-wordlist (GPL), and counts from the Vietnamese subtitles of TED
 * talks in the IWSLT 2015 corpus, github.com/stefan-it/nmt-en-vi.
 */
final class TelexLexiconData {
    private TelexLexiconData() {
    }

'''+arr('VIETNAMESE',enc([(w,q(n,tot)) for w,n in ws]))+arr('ENGLISH',enc([(w,q(n,et)) for w,n in es]))+arr('PAIRS',p)+'}\n')
