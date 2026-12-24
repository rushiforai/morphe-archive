import assert from 'node:assert/strict';
import test from 'node:test';
import { labels, pick } from '../../scripts/device-ui.mjs';

test('reads labels with their centres and prefers an exact match', () => {
  const all = labels('<node text="" content-desc="Mark &amp; close" bounds="[0,0][100,50]" /><node text="Close" content-desc="" bounds="[10,20][30,40]" /><node text="" content-desc="" bounds="[0,0][1,1]" />');
  assert.deepEqual(all, [{ text: 'Mark & close', x: 50, y: 25 }, { text: 'Close', x: 20, y: 30 }]);
  assert.equal(pick(all, 'close')?.x, 20);
  assert.equal(pick(all, 'mark')?.x, 50);
  assert.equal(pick(all, 'missing'), undefined);
});
