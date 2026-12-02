"""Connect the verified dev.32 app chooser and sender to the CAF adapters."""
import re
import sys
from pathlib import Path

APP = 'Lcom/sauzask/nicoid/'
BRIDGE = 'Lapp/nicoid/castmigration/'
SERVICE = APP + 'NicoidChormecastSenderService;'
RECEIVER = SERVICE[:-1] + '$a;'
PICKER = APP + 'NicoidChromecastReceiverSelect;'
CONNECTION = BRIDGE + 'NicoidCastServiceConnection;'
CALLBACK = CONNECTION[:-1] + '$ServiceCallbacks;'
PICKER_CONNECTION = BRIDGE + 'NicoidCastPickerConnection;'
DEVICE = 'Lcom/google/android/gms/cast/CastDevice;'
OLD = 'Le/d/b/b/'
OLD_CONNECTION = OLD + 'e/k/e;'
OLD_API = OLD + 'd/a$b$a;'
STRING = 'Ljava/lang/String;'
NOTICE = f'a({STRING}{STRING}{STRING}Landroid/app/PendingIntent;)V'


def substitute(data, source, destination):
    if data.count(source) != 1:
        raise ValueError(f'Expected exactly one match for {source!r}')
    return data.replace(source, destination)


def method(data, signature, body):
    pattern = r'(?ms)(^\.method [^\n]+ ' + re.escape(signature) + r'\n).*?^\.end method'
    result, count = re.subn(pattern, lambda m: m[1] + body + '\n.end method', data)
    if count != 1:
        raise ValueError(f'Expected exactly one method {signature}')
    return result


def port_picker(data):
    data = substitute(data, '\n# instance fields\n',
                      f'\n# instance fields\n.field private cafRoutes:{PICKER_CONNECTION}\n')
    start = data.index('    invoke-static {p0}, Ld/p/n/f;->a(Landroid/content/Context;)Ld/p/n/f;')
    end = data.index('.end method', start)
    data = data[:start] + f'''
    iget-object v0, p0, {PICKER}->E:Landroid/widget/ListView;
    iget-object v1, p0, {PICKER}->G:Le/e/a/x0;
    iget-object v2, p0, {PICKER}->D:Ljava/util/ArrayList;
    const-class v3, {SERVICE}
    invoke-static {{p0, v0, v1, v2, v3}}, {PICKER_CONNECTION}->create(Landroid/app/Activity;Landroid/widget/ListView;Landroid/widget/BaseAdapter;Ljava/util/ArrayList;Ljava/lang/Class;){PICKER_CONNECTION}
    move-result-object v0
    iput-object v0, p0, {PICKER}->cafRoutes:{PICKER_CONNECTION}
    return-void
''' + data[end:]
    for state, call, parent in [('onPause', 'close', APP + 'NicoidActivity;'),
                                ('onResume', 'start', 'Landroidx/fragment/app/FragmentActivity;')]:
        hooks = f'''    iget-object v0, p0, {PICKER}->cafRoutes:{PICKER_CONNECTION}
    if-eqz v0, :continue
    invoke-virtual {{v0}}, {PICKER_CONNECTION}->{call}()V
    :continue
'''
        original = f'    invoke-super {{p0}}, {parent}->{state}()V\n'
        data = method(data, state + '()V', '    .registers 2\n'
                      + (hooks + original if state == 'onPause' else original + hooks)
                      + '    return-void')
    return data


def port_sender(data):
    data = substitute(data, '.implements Le/e/a/l3/m;', f'.implements Le/e/a/l3/m;\n.implements {CALLBACK}')
    for field in 'ABC':
        data, count = re.subn(rf'(?m)^\.field public {field}:Le/d/b/b/[^\n]+\n', '', data)
        if count != 1:
            raise ValueError(f'Expected callback field {field}')
    data = substitute(data, f'.field public final z:{OLD}d/a$e;', f'.field public final z:{RECEIVER}')
    start = data.index(f'    iput-object v0, p0, {SERVICE}->z:{OLD}d/a$e;')
    end = data.index('    return-void', start)
    data = data[:start] + f'    iput-object v0, p0, {SERVICE}->z:{RECEIVER}\n\n' + data[end:]
    start = data.index('.method public final d()V')
    end = data.index('    :cond_23', start)
    data = data[:start] + f'''.method public final d()V
    .registers 4
    iget-object v0, p0, {SERVICE}->c:{CONNECTION}
    if-eqz v0, :cond_3d
    invoke-virtual {{v0}}, {CONNECTION}->close()V
''' + data[end:]
    original = '    invoke-super {p0, p1, p2, p3}, Landroid/app/Service;->onStartCommand(Landroid/content/Intent;II)I'
    data = substitute(data, original, '''    if-nez p1, :caf_non_null
    invoke-virtual {p0}, Landroid/app/Service;->stopSelf()V
    const/4 v0, 0x2
    return v0
    :caf_non_null
''' + original)

    start = data.index('    :cond_185\n    const-string p2, "castdevice"')
    end = data.index('    :cond_208', start)
    data = data[:start] + f'''    :cond_185
    const-string p2, "nicoid.cast.route"
    invoke-virtual {{p1, p2}}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v4
    if-eqz v4, :caf_stop
    iget-object v0, p0, {SERVICE}->c:{CONNECTION}
    if-nez v0, :cond_208
    const-string p2, "castdevicename"
    invoke-virtual {{p1, p2}}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;
    move-result-object p3
    iput-object p3, p0, {SERVICE}->l:{STRING}
    const-string p2, "\\u63a5\\u7d9a\\u4e2d"
    invoke-virtual {{p0, p3, p2, v3, v3}}, {SERVICE}->{NOTICE}
    invoke-static {{p0, p0}}, {CONNECTION}->create(Landroid/content/Context;{CALLBACK}){CONNECTION}
    move-result-object v0
    if-eqz v0, :caf_stop
    iput-object v0, p0, {SERVICE}->c:{CONNECTION}
    invoke-virtual {{v0, v4}}, {CONNECTION}->select({STRING})Z
    move-result v0
    if-nez v0, :cond_208
    :caf_stop
    invoke-virtual {{p0}}, Landroid/app/Service;->stopSelf()V
    return v1
''' + data[end:]
    removal = (r'(?m)^    (?:sget-object [vp]\d+, ' + re.escape(OLD + 'd/a;->c:' + OLD + 'd/a$b;')
               + r'|check-cast [vp]\d+, ' + re.escape(OLD_API) + ')$')
    data, count = re.subn(removal, '    nop', data)
    if count != 10:
        raise ValueError(f'Expected ten legacy API loads and casts, found {count}')

    def send(match):
        args = match[1].split(', ')
        if len(args) != 4:
            raise ValueError(f'Unexpected legacy Cast send operands: {args}')
        return 'invoke-virtual {' + ', '.join(args[1:]) + f'}}, {CONNECTION}->send({STRING}{STRING})V'

    data, count = re.subn(r'invoke-virtual \{([^}]+)\}, ' +
                         re.escape(f'{OLD_API}->a({OLD_CONNECTION}{STRING}{STRING}){OLD}e/k/g;'), send, data)
    if count != 3:
        raise ValueError(f'Expected three protocol sends, found {count}')
    data = substitute(data, f'invoke-virtual {{p1, p2, v2, v3}}, {OLD_API}->a({OLD_CONNECTION}D)V',
                      f'invoke-virtual {{p2, v2, v3}}, {CONNECTION}->volume(D)V')
    data = data.replace(OLD_CONNECTION, CONNECTION)
    if OLD in data:
        raise ValueError('Unexpected remaining legacy Cast API')
    return data + f'''

.method public final onCastReady({STRING}{DEVICE}D)V
    .registers 11
    iput-object p1, p0, {SERVICE}->e:{STRING}
    iput-object p2, p0, {SERVICE}->d:{DEVICE}
    iput-wide p3, p0, {SERVICE}->g:D
    iget-object v0, p0, {SERVICE}->l:{STRING}
    const-string v1, "\\u63a5\\u7d9a\\u5b8c\\u4e86"
    invoke-virtual {{v0, v1}}, Ljava/lang/String;->concat({STRING}){STRING}
    move-result-object v2
    const/4 v3, 0x0
    invoke-virtual {{p0, v0, v1, v2, v3}}, {SERVICE}->{NOTICE}
    const/4 v0, 0x1
    sput-boolean v0, {SERVICE}->D:Z
    return-void
.end method

.method public final onCastMessage({STRING})V
    .registers 3
    iget-object v0, p0, {SERVICE}->z:{RECEIVER}
    invoke-virtual {{v0, p1}}, {RECEIVER}->onReceiverMessage({STRING})V
    return-void
.end method

.method public final onCastDisconnected()V
    .registers 1
    invoke-virtual {{p0}}, Landroid/app/Service;->stopSelf()V
    return-void
.end method
'''


def port_receiver(data):
    result = substitute(data, f'.implements {OLD}d/a$e;\n', '')
    if f'onReceiverMessage({STRING})V' not in result:
        raise ValueError('The dev.32 protocol handler is absent')
    return result


if __name__ == '__main__':
    old, new = map(Path, sys.argv[1:])
    for owner, port in {PICKER: port_picker, SERVICE: port_sender, RECEIVER: port_receiver}.items():
        name = owner[1:-1] + '.smali'
        original, = old.glob(f'*/{name}')
        destination = new / name
        destination.parent.mkdir(parents=True, exist_ok=True)
        destination.write_text(port(original.read_text()))
