import unittest
from pathlib import Path
from page251 import *
class PageCacheHooks(unittest.TestCase):
    def test_miss_only(self):
        body=".registers 12\n->lookup(Ljava/lang/String;J)[B\n->await(\n"+FETCH+"\n    invoke-static {}, Ljava/lang/System;->nanoTime()J\n\n    move-result-wide v3\n\n"+SAVE
        out=input251(body)
        self.assertIn("{p0, v1, v5, v6}",out)
        self.assertEqual(out.count("->cacheTime251()J"),1)
        self.assertIn(SAVE,out)
        with self.assertRaises(ValueError):input251(body.replace("v1 .. v6","v2 .. v7"))
    def test_invalidation(self):
        body=".registers 5\nmonitor-enter\n->generation:J\n->generation:J\n"+FLIGHTS+"\nmonitor-exit"
        out=refresh251(body)
        self.assertLess(out.index("->invalidate251()V"),out.index("monitor-exit"))
        with self.assertRaises(ValueError):refresh251(body.replace("monitor-enter",""))
        self.assertIn("->refresh()V",clear251(".registers 3\n"+CLEAN))
    def test_scoped_source(self):
        source=Path(__file__).with_name("TabMotion241.java").read_text()
        for guard in ('CookieHandler.getDefault()==null','ReadOnlyConnection239".equals','publicHeaders251(c.getRequestProperties())','generation==pageGeneration251','epoch251(epoch)','getJSONArray("items")','PAGE_TTL251=30000L','PAGE_COUNT251=8','MessageDigest.isEqual','PAGE_TIME251.remove()'):
            self.assertIn(guard,source)
        self.assertNotIn("openConnection()",source[source.index("private static final Object PAGE_LOCK251"):])
if __name__=="__main__":unittest.main()
