"""Regression test for Windows read-only Git objects and pinned dependency restore."""
import importlib.util
import json
import os
from pathlib import Path
import stat
import subprocess
import tempfile
import unittest
from unittest.mock import patch

spec = importlib.util.spec_from_file_location(
    "fetch_dependencies", Path(__file__).resolve().parents[1] / "scripts/fetch-dependencies.py"
)
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)


class DependencyRestoreTests(unittest.TestCase):
    def test_readonly_removal_retries_and_removes_file(self):
        with tempfile.TemporaryDirectory() as temp:
            obj = Path(temp) / "git-object"
            obj.write_bytes(b"test")
            obj.chmod(stat.S_IREAD)
            unlink = os.unlink
            with patch.object(os, "unlink", side_effect=lambda path: unlink(path)) as mocked:
                module.retry_readonly_removal(mocked, obj, PermissionError("read-only"))
                mocked.assert_called_once_with(obj)
            self.assertFalse(obj.exists())

    def test_pinned_checkout_and_idempotence(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            origin = root / "origin"
            origin.mkdir()
            subprocess.run(["git", "init", "-q", "--object-format=sha1", str(origin)], check=True)
            (origin / "fixture.txt").write_text("pinned source")
            subprocess.run(["git", "-C", str(origin), "add", "fixture.txt"], check=True)
            subprocess.run(["git", "-C", str(origin), "-c", "user.name=Test", "-c",
                            "user.email=test@example.invalid", "commit", "-qm", "fixture"], check=True)
            sha = module.git("-C", str(origin), "rev-parse", "HEAD")
            (root / "UPSTREAM_VERSION.json").write_text(json.dumps({
                "submodules": [{"path": "vendor/fixture", "url": str(origin), "commit": sha}]
            }))
            module.restore_dependencies(root)
            dest = root / "vendor/fixture"
            self.assertEqual((dest / "fixture.txt").read_text(), "pinned source")
            self.assertEqual((dest / ".masgel-pinned-commit").read_text().strip(), sha)
            self.assertFalse((dest / ".git").exists())
            module.restore_dependencies(root)
            (dest / ".masgel-pinned-commit").unlink()
            with self.assertRaises(SystemExit):
                module.restore_dependencies(root)


if __name__ == "__main__":
    unittest.main(verbosity=2)
