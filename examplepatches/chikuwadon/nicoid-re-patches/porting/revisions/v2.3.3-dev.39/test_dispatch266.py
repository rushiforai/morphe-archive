import unittest
from audit_dispatch266 import *

class Tests(unittest.TestCase):
    def test_references_are_not_migration(self):
        p={"helpers":{"declared_classes":{DISPATCHER:{},CALLBACK:{},COMPONENT:{}},
                      "method_references":[PLATFORM+"->registerOnBackInvokedCallback(ILandroid/window/OnBackInvokedCallback;)V"]}}
        result=summarize(p)
        self.assertTrue(result["dispatcher_declared"])
        self.assertTrue(result["platform_dispatcher_referenced"])
        self.assertFalse(result["migration_proven"])
    def test_absence_not_migration(self):
        self.assertFalse(summarize({})["migration_proven"])
        self.assertFalse(summarize({})["dispatcher_declared"])
if __name__=="__main__":unittest.main()
