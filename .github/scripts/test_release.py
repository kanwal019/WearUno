import os
import subprocess
import tempfile
import unittest

from release import bump, plan


class ReleaseTests(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.addCleanup(os.chdir, os.getcwd())
        os.chdir(temp.name)
        self.git("init", "-b", "main")
        self.commit("Initial prototype")

    def git(self, *args):
        subprocess.run(["git", "-c", "user.email=test@example.com", "-c",
                        "user.name=Test", "-c", "commit.gpgSign=false", *args],
                       check=True, capture_output=True, encoding="utf-8")

    def commit(self, message):
        self.git("commit", "--allow-empty", "-m", message)

    def test_bootstrap_retry_and_skip(self):
        self.assertEqual(plan(), ("0.1.0", 1))
        self.git("tag", "v0.1.0")
        self.assertEqual(plan(), ("0.1.0", 1))
        self.commit("docs: installation")
        self.assertIsNone(plan())

    def test_highest_bump_and_numeric_order(self):
        self.git("tag", "v0.9.8")
        self.commit("feat(wheel): change colors")
        self.commit("fix: correct pointer")
        self.assertEqual(plan(), ("0.10.0", 2))
        self.git("tag", "v0.10.0")
        self.commit("🐛Fix tap target")
        self.assertEqual(plan(), ("0.10.1", 3))
        self.commit("refactor!: replace saved game format")
        self.assertEqual(plan(), ("1.0.0", 3))

    def test_conventions(self):
        self.assertEqual(bump("fix(ui): trim labels"), 1)
        self.assertEqual(bump("perf: cache paint"), 1)
        self.assertEqual(bump("✨Add mode"), 2)
        self.assertEqual(bump("feat: add mode\n\nBREAKING CHANGE: reset settings"), 3)
        self.assertEqual(bump("chore: update actions"), 0)
        self.assertEqual(bump("prefix: fix: typo"), 0)

    def test_stale_commit_cannot_issue_release(self):
        self.commit("feat: new mode")
        self.git("tag", "v0.2.0")
        self.git("checkout", "--detach", "HEAD^")
        with self.assertRaises(SystemExit):
            plan()
