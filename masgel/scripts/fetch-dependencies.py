#!/usr/bin/env python3
"""Restore exact pinned dependency sources without overwriting existing source."""
import json
import os
from pathlib import Path
import shutil
import stat
import subprocess
import tempfile


def git(*args, **kwargs):
    return subprocess.check_output(["git", *args], text=True, **kwargs).strip()


def retry_readonly_removal(function, path, exc):
    """Git objects are often read-only on Windows; retry only permission errors."""
    if not isinstance(exc, PermissionError) or function not in (os.unlink, os.remove, os.rmdir):
        raise exc
    os.chmod(path, os.stat(path).st_mode | stat.S_IWRITE)
    function(path)


def remove_git_metadata(path):
    # onexc is available from Python 3.12; support earlier Python versions too.
    import sys
    if sys.version_info >= (3, 12):
        shutil.rmtree(path, onexc=retry_readonly_removal)
    else:
        shutil.rmtree(path, onerror=lambda fn, p, info: retry_readonly_removal(fn, p, info[1]))


def restore_dependencies(root):
    meta = json.loads((root / "UPSTREAM_VERSION.json").read_text())
    for dep in meta["submodules"]:
        dest = root / dep["path"]
        expected = dep["commit"]
        stamp = dest / ".masgel-pinned-commit"
        if dest.exists() and any(dest.iterdir()):
            if stamp.is_file() and stamp.read_text().strip() == expected:
                print("Present:", dep["path"])
                continue
            if (
                (dest / ".git").exists()
                and git("-C", str(dest), "rev-parse", "HEAD") == expected
                and not git("-C", str(dest), "status", "--porcelain")
            ):
                print("Git submodule present:", dep["path"])
                continue
            raise SystemExit(f"Refusing to replace existing {dest}. Check its contents manually.")
        dest.parent.mkdir(parents=True, exist_ok=True)
        with tempfile.TemporaryDirectory(dir=dest.parent) as tmp:
            checkout = Path(tmp) / "checkout"
            # Project uses SHA-256 but pinned external dependency commits use SHA-1.
            object_format = "sha1" if len(expected) == 40 else "sha256"
            subprocess.run(["git", "init", "-q", f"--object-format={object_format}", str(checkout)], check=True)
            subprocess.run(["git", "-C", str(checkout), "fetch", "--depth=1", dep["url"], expected], check=True)
            subprocess.run(["git", "-C", str(checkout), "checkout", "--detach", "FETCH_HEAD"], check=True)
            if git("-C", str(checkout), "rev-parse", "HEAD") != expected:
                raise SystemExit("Dependency commit mismatch")
            remove_git_metadata(checkout / ".git")
            (checkout / ".masgel-pinned-commit").write_text(expected + "\n")
            if dest.exists():
                dest.rmdir()
            os.replace(checkout, dest)
            print("Restored:", dep["path"], expected)


if __name__ == "__main__":
    restore_dependencies(Path(__file__).resolve().parents[2])
