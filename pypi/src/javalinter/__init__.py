"""Install the bundled document into an Eclipse project."""

from __future__ import annotations

import argparse
import base64
import hashlib
import re
import sys
from importlib.resources import files
from pathlib import Path


def _project_root(explicit: Path | None) -> Path:
    if explicit is not None:
        root = explicit.resolve(strict=True)
        if root.is_dir():
            return root
        raise OSError(f"Project directory expected: {root}")
    current = Path.cwd()
    for root in (current, *current.parents):
        if (root / ".project").is_file():
            return root
    raise OSError("Run inside an Eclipse project or pass its root after install or uninstall.")


def _create(path: Path, contents: bytes) -> None:
    output = path.open("xb")
    try:
        with output:
            output.write(contents)
    except OSError:
        path.unlink(missing_ok=True)
        raise


def _install(destination: Path, receipt: Path) -> None:
    encoded = files(__package__).joinpath("super.txt.b64").read_bytes()
    contents = base64.b64decode(encoded, validate=True)
    receipt_contents = hashlib.sha256(contents).hexdigest().encode("ascii")
    _create(receipt, receipt_contents)
    try:
        _create(destination, contents)
    except OSError:
        receipt.unlink()
        raise
    print(f"Created {destination}")
    print("To remove it, run: python3 -m javalinter uninstall [PROJECT_DIR]")


def _uninstall(destination: Path, receipt: Path) -> None:
    if not receipt.exists() and not receipt.is_symlink():
        print("No file installed by javalinter was found in this project.")
        return
    if receipt.is_symlink() or not receipt.is_file():
        raise OSError(f"Invalid install receipt: {receipt}")
    expected = receipt.read_bytes()
    if not re.fullmatch(rb"[0-9a-f]{64}", expected):
        raise OSError(f"Invalid install receipt: {receipt}")
    if destination.exists() or destination.is_symlink():
        if destination.is_symlink() or not destination.is_file():
            raise OSError(f"Refusing to remove an unmanaged file: {destination}")
        if hashlib.sha256(destination.read_bytes()).hexdigest().encode("ascii") != expected:
            raise OSError(f"Refusing to remove a modified file: {destination}")
        destination.unlink()
        print(f"Removed {destination}")
    receipt.unlink()


def main() -> int:
    parser = argparse.ArgumentParser(prog="javalinter")
    parser.add_argument("action", nargs="?", choices=("install", "uninstall"), default="install")
    parser.add_argument("project_dir", nargs="?", type=Path, help="Eclipse project root")
    args = parser.parse_args()
    try:
        root = _project_root(args.project_dir)
        destination = root / "RMIServer.java"
        receipt = root / ".javalinter-rmiserver.sha256"
        lock = root / ".javalinter-lock"
        lock.mkdir()
        try:
            if args.action == "install":
                _install(destination, receipt)
            else:
                _uninstall(destination, receipt)
        finally:
            lock.rmdir()
    except OSError as error:
        print(f"javalinter: {error}", file=sys.stderr)
        return 1
    return 0
