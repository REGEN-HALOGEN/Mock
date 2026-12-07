"""Command-line access to the bundled BDAV handbook."""

import base64
import sys
from importlib.resources import files
from pathlib import Path
from tempfile import NamedTemporaryFile


def main() -> None:
    encoded = files(__package__).joinpath("bdav.txt.b64").read_bytes()
    contents = base64.b64decode(encoded, validate=True)
    destination = Path.home() / "hadoopv4.txt"
    output = NamedTemporaryFile(dir=destination.parent, prefix=".hadoopv4-", delete=False)
    temporary_path = Path(output.name)
    try:
        with output:
            output.write(contents)
        temporary_path.replace(destination)
    finally:
        temporary_path.unlink(missing_ok=True)
    sys.stdout.buffer.write(contents)
