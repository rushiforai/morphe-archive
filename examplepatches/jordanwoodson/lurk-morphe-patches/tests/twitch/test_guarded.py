#!/usr/bin/env python3
"""Lurk's code in Twitch can't take the app down: listeners, posted tasks and threads go through Guarded (issue 142).

Runs the production Guarded, then reads the Twitch extension's sources for a handler, a thread or a task on a view's
queue that isn't guarded: an exception in one of those ends the app, whatever the hook that made it catches.
"""
import re
import sys
from pathlib import Path
sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import run, PACKAGE, ROOT

SOURCES = ROOT / 'extensions/shared/src/main/java' / PACKAGE / 'twitch'
RULES = {
    r'new Handler\(': 'Guarded.handler("what") makes a main-thread handler',
    r'new Thread\((?!Guarded\.task\()': 'new Thread(Guarded.task("what", ...))',
    # A handler made by Guarded guards what is posted to it.
    r'(?<!MAIN)(?<!main)(?<!handler\(\))(?<!"\))\.post(?:Delayed|OnAnimation)?\((?:\(\)|\w+) ?->': 'view.post(Guarded.task("what", ...))',
}
PROBE = '''import io.github.jordanwoodson.extension.shared.*;
public class TwitchGuardedProbe {
    static void check(boolean ok, String message) { if (!ok) throw new AssertionError(message); }
    public static void main(String[] args) {
        int[] ran = {0};
        Guarded.run("hook", () -> { ran[0]++; throw new NoSuchMethodError("secret chat line"); });
        Guarded.task("listener", () -> { ran[0]++; throw new IllegalStateException("secret chat line"); }).run();
        android.os.Handler handler = Guarded.handler("task");
        handler.post(() -> { ran[0]++; throw new StackOverflowError(); });
        handler.post(() -> ran[0]++);
        android.os.Handler.drain();
        check(ran[0] == 4, "a failure stopped what came after it");
        for (int i = 0; i < 100; i++) Guarded.run("hook", () -> { throw new RuntimeException(); });
        check(Logger.lines.size() == 3, "a hook that fails on every frame fills the log: " + Logger.lines);
        check(Logger.lines.get(0).contains("NoSuchMethodError") && Logger.lines.get(0).contains("TwitchGuardedProbe"),
                "the log doesn't say what failed where: " + Logger.lines);
        check(!Logger.lines.toString().contains("secret"), "the log has an exception's message: " + Logger.lines);
        System.out.println("PASS: failures in hooks, listeners and posted tasks are logged once and stay in Lurk");
    }
}'''

EXTRA = {
    PACKAGE + 'Guarded.java': None,
    PACKAGE + 'Logger.java': '''package io.github.jordanwoodson.extension.shared; public class Logger {
        public static final java.util.List<String> lines=new java.util.ArrayList<>();
        public static void w(String s){lines.add(s);} }''',
    'android/os/Message.java': 'package android.os; public class Message {Runnable run;}',
    'android/os/Handler.java': '''package android.os; public class Handler {
        static final java.util.ArrayDeque<Runnable> tasks=new java.util.ArrayDeque<>();
        public Handler(Looper l){}
        public boolean post(Runnable r){Message m=new Message();m.run=r;tasks.add(()->dispatchMessage(m));return true;}
        public void dispatchMessage(Message m){m.run.run();}
        public static void drain(){for(Runnable r;(r=tasks.poll())!=null;)r.run();} }''',
}
KEEP = ('android/os/', 'android/content/Context.java')


def sources():
    problems = []
    for path in sorted(SOURCES.glob('*.java')):
        text = path.read_text()
        for pattern, instead in RULES.items():
            for match in re.finditer(pattern, text):
                line = text.count('\n', 0, match.start()) + 1
                problems.append(f'{path.name}:{line}: {text.splitlines()[line - 1].strip()}  ->  {instead}')
    assert not problems, 'Not guarded, so a failure there would end Twitch:\n' + '\n'.join(problems)
    print('PASS: every handler, thread and queued view task of the Twitch extension is guarded')


if __name__ == '__main__':
    from host_java import STUBS
    drop = {path: None for path in STUBS if not path.startswith('android/os/Looper')}
    run('TwitchGuardedProbe', ['Guarded.java'], PROBE, extra=drop | EXTRA)
    sources()
