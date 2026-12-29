"""Print only selected timings from a Gradle --profile report; don't export the report."""
from html.parser import HTMLParser
from pathlib import Path
import re
import sys

PHASES = ('Total Build Time', 'Startup', 'Settings and buildSrc', 'Loading Projects',
          'Configuring Projects', 'All dependencies', 'Artifact Transforms', 'Task Execution')
TASKS = (':patches:compileJava', ':patches:compileKotlin', ':patches:compileNicoidHelpers',
         ':extensions:extension:compileReleaseJavaWithJavac', ':extensions:extension:compileReleaseKotlin')


class Timings(HTMLParser):
    def __init__(self):
        super().__init__()
        self.rows, self.row, self.cell = {}, [], None

    def handle_starttag(self, tag, attrs):
        if tag == 'tr':
            self.row = []
        if tag == 'td':
            self.cell = ''

    def handle_data(self, data):
        if self.cell is not None:
            self.cell += data

    def handle_endtag(self, tag):
        if tag == 'td' and self.cell is not None:
            self.row.append(self.cell.strip())
            self.cell = None
        if tag == 'tr' and len(self.row) >= 2:
            label, duration = self.row[:2]
            if label in PHASES + TASKS and re.fullmatch(r'[0-9. dhms]+', duration):
                self.rows[label] = duration


def main(folder):
    files = sorted(folder.glob('profile-*.html'))
    if not files:
        raise SystemExit('Gradle trace profile missing')
    times = Timings()
    times.feed(files[-1].read_text(encoding='utf-8'))
    if set(PHASES + TASKS) != times.rows.keys():
        missing = sorted(set(PHASES + TASKS) - times.rows.keys())
        raise SystemExit('Missing Gradle timings: '+', '.join(missing))
    for key in PHASES + TASKS:
        print(f'Gradle | {key} | {times.rows[key]}')
    print('Concurrent task and dependency durations can overlap; do not add them to elapsed wall time.')


if __name__ == '__main__':
    main(Path(sys.argv[1]))
