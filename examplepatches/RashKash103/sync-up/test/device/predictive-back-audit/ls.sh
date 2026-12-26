#!/usr/bin/env bash
# ls.sh: lists clickable views on screen: id | text | desc | center
A=~/Android/Sdk/platform-tools/adb
for i in 1 2 3 4 5; do $A shell rm -f /sdcard/ui.xml; $A shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; $A shell cat /sdcard/ui.xml 2>/dev/null | grep -q hierarchy && break; sleep 1; done
$A shell cat /sdcard/ui.xml | uv run -q python -c "
import sys,re
x=sys.stdin.read()
for n in re.findall(r'<node [^>]*>',x):
    a=dict(re.findall(r'([\w-]+)=\"([^\"]*)\"',n))
    if a.get('clickable')!='true' and a.get('long-clickable')!='true': continue
    b=list(map(int,re.findall(r'\d+',a['bounds'])))
    print(a.get('resource-id','').split('/')[-1],'|',a.get('text','')[:30],'|',a.get('content-desc','')[:30],'|',(b[0]+b[2])//2,(b[1]+b[3])//2)
"
