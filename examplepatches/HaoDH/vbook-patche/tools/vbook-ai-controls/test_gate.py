"""Execute the small helper's actual instruction subset, including branch paths."""
from pathlib import Path
import json,re,unittest

SOURCE=(Path(__file__).parent/'smali/haodh/EditingGate.smali').read_text(encoding='utf-8')

def execute(name,args):
    body=re.search(r'\.method public static '+name+r'\(.*?\n(.*?)\.end method',SOURCE,re.S)[1]
    code=[s.strip() for s in body.splitlines() if s.strip() and not s.strip().startswith('.')]
    labels={line:i for i,line in enumerate(code) if line.startswith(':')}
    regs={'p'+str(i):v for i,v in enumerate(args)};pc=0;result=None
    for _ in range(100):
        line=code[pc];pc+=1
        if line.startswith(':'):continue
        if line.startswith('if-'):
            op,reg,label=re.split(r'[ ,]+',line)
            zero=not regs[reg]
            if zero==(op=='if-eqz'):pc=labels[label]
        elif line.startswith('const-string '):
            reg,value=line[len('const-string '):].split(', ',1);regs[reg]=json.loads(value)
        elif line.startswith('const/4 '):
            reg,value=line[len('const/4 '):].split(', ');regs[reg]=int(value,16)
        elif line.startswith('invoke-'):
            names=re.search(r'\{(.*?)\}',line)[1].split(', ');values=[regs[r] for r in names]
            if '->equals(' in line:result=values[0]==values[1]
            elif '->matches(' in line:result=bool(re.fullmatch(values[1],values[0]))
            elif '->isVietnamese(' in line:result=execute('isVietnamese',values)
            else:raise AssertionError(line)
        elif line.startswith('move-result '):regs[line.split()[1]]=result
        elif line.startswith('return '):return bool(regs[line.split()[1]])
        else:raise AssertionError(line)
    raise AssertionError('Unbounded helper')

class Gate(unittest.TestCase):
    def test_scoped_editing(self):
        for engine in ['197de470c37763badfff4eac96dd2e1b','6910cba463b7d84ec5281da0045facb2']:
            for language in ['vi','vi-VN','VI_vn']:
                self.assertTrue(execute('allow',[engine,language,language]))
            for source,target in [('zh','vi'),('vi','en'),('vi','qaa'),(None,'vi'),('vi',None),('vietnamese','vi')]:
                self.assertFalse(execute('allow',[engine,source,target]))
        for engine in [None,'qt','other-plugin','']:
            self.assertFalse(execute('allow',[engine,'vi','vi']))

if __name__=='__main__':unittest.main()
