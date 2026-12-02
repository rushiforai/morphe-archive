"""Check that the verified Cast merge inserts declarations only."""
from difflib import SequenceMatcher
from pathlib import Path
import sys

old, candidate = (Path(name).read_text().splitlines() for name in sys.argv[1:])
comparison = SequenceMatcher(a=old, b=candidate, autojunk=False)
changes = [change for change in comparison.get_opcodes() if change[0] != "equal"]
assert changes and all(change[0] == "insert" for change in changes)
added = [line for _, _, _, start, end in changes for line in candidate[start:end]]
text = "\n".join(added)
for name in (
    "com.google.android.gms.policy_cast_dynamite",
    "com.google.android.gms.cast.framework.OPTIONS_PROVIDER_CLASS_NAME",
    "app.nicoid.castmigration.NicoidCastOptionsProvider",
    "com.google.android.gms.cast.framework.media.MediaIntentReceiver",
    "com.google.android.gms.cast.framework.ReconnectionService",
    "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
):
    assert text.count(f'="{name}"') == 1, name
assert text.count('android:exported(0x01010010)=false') == 5
assert text.count('android:protectionLevel(0x01010009)=0x00000002') == 1
assert text.count('="com.sauzask.nicoid.hls.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"') == 2
assert "uses-sdk" not in text
print("PASS original manifest declarations preserved and five staged components non-exported")
