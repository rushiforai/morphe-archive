"""Fail-closed consolidated source and archive contract tests (no private inputs)."""
import copy
import json
import unittest

import reproduce


class ConsolidatedPlan(unittest.TestCase):
    def setUp(self):
        self.plan = json.loads((reproduce.HERE/'plan.json').read_text())

    def test_reviewed_plan(self):
        reproduce.validate_plan(self.plan)

    def test_scope_and_pin_rejected(self):
        for key, value in [('type','Lunreviewed/Type;'),('kind','add'),
                           ('path','../outside.json'),('sha256','0'*64)]:
            plan = copy.deepcopy(self.plan)
            plan['classes.dex']['types'][0][key] = value
            with self.assertRaises(ValueError):
                reproduce.validate_plan(plan)

    def test_splices(self):
        self.assertEqual(reproduce.splice(b'a\nb\nc\n',[[1,2,['x\n']]]),b'a\nx\nc\n')
        for edits in ([[2,1,[]]],[[0,2,[]],[1,2,[]]],[[0,4,[]]],[[True,1,[]]]):
            with self.assertRaises(ValueError):
                reproduce.splice(b'a\nb\nc\n',edits)


if __name__=='__main__':
    unittest.main()
