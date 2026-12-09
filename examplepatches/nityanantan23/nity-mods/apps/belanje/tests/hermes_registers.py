#!/usr/bin/env python3
"""Execute the production injector against a small HBC96 fixture in Hermes.

Requires hermes-dec==0.1.8 and Hermes v0.13.0 hermes/hermesc binaries.
Usage: python tests/hermes_registers.py /path/to/hermes /path/to/hermesc
"""
import hashlib
import importlib.util
from io import BytesIO
from pathlib import Path
import subprocess
import sys
import tempfile
from hermes_dec.parsers.hbc_file_parser import HBCReader
from hermes_dec.parsers.hbc_bytecode_parser import parse_hbc_bytecode

root = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location('injector', root / 'scripts/prepare_ui_delta.py')
injector = importlib.util.module_from_spec(spec)
spec.loader.exec_module(injector)

fixture = r'''
var bootstraps = 0, wraps = 0;
globalThis.eval = eval;
function helper(a,b,c,d,e) { return [a,b,c,d,e].join(':'); }
function victim(a,b,c,d,e) {
  var value = helper(a,b,c,d,e);
  if (a === 'throw') throw new Error('expected');
  return {value:value};
}
function capturePlan() {
  var plan=globalThis.getInputPlan(0);
  globalThis.readPlan=function(){return plan;};
  return plan;
}
// Include the wrapper's identifier in the original string table.
globalThis.placeholder = {premium:null};
for (var i=0; i<3; ++i) {
  var got = victim('one','two','three','four','five');
  if (got.value !== 'one:two:three:four:five') throw new Error('lost original call arguments');
  if (got.wrapped !== true) throw new Error('lost wrapper result');
}
try { victim('throw','two','three','four','five'); throw new Error('lost exception'); }
catch (e) { if (e.message !== 'expected') throw e; }
globalThis.getInputPlan=function(){return 'free';};
if(capturePlan()!=='both'||globalThis.readPlan()!=='both')throw new Error('closure captured the unmodified plan');
if (bootstraps !== 1 || wraps !== 4) throw new Error('cache or invocation count failed');
print('PASS: Hermes calls, original arguments, injected locals, return values, exceptions and cached initialization');
'''
payload = "(function(g){bootstraps++;return g.__NITY_MODS_2__={premium:function(x){wraps++;if(typeof x==='string')return 'both';x.wrapped=true;return x;}};})(globalThis)"

with tempfile.TemporaryDirectory() as directory:
    directory = Path(directory)
    source = directory / 'fixture.js'
    source.write_text(fixture)
    original = directory / 'original.hbc'
    subprocess.run([sys.argv[2], '-O', '-g0', '-emit-binary', '-out', str(original), str(source)], check=True)
    data = original.read_bytes()
    reader = HBCReader()
    reader.read_whole_file(BytesIO(data))
    fid = next(i for i,h in enumerate(reader.function_headers) if reader.strings[h.functionName] == 'victim')
    capture_id=next(i for i,h in enumerate(reader.function_headers) if reader.strings[h.functionName]=='capturePlan')
    capture_store=next(i for i in parse_hbc_bytecode(reader.function_headers[capture_id],reader) if i.inst.name=='StoreToEnvironment')
    patched, _, _ = injector.prepare(data, expected_sha=hashlib.sha256(data).hexdigest(),
                                    targets=[(fid,'premium'),(capture_id,'premium',capture_store.original_pos,capture_store.arg3)], payload_override=payload)
    output = directory / 'patched.hbc'
    output.write_bytes(patched)
    subprocess.run([sys.argv[1], str(output)], check=True)
