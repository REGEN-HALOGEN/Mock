# hadoop3v

The `hadoop3v` terminaltool for hadoop documentation.

## Install and run

Create a virtual environment on Ubuntu:

```sh
python3 -m venv bdav-env
. bdav-env/bin/activate
```

After publication to PyPI, install and run the package:

```sh
python3 -m pip install bdav
python3 -m bdav
```

You can also host the unchanged wheel file on a web server or as a release
asset. Install it from its direct URL, then run the same module:

```sh
python3 -m pip install https://example.org/releases/bdav-1.0.0-py3-none-any.whl
python3 -m bdav
```

## Build and publish

From this directory, run these commands in a Python environment with `build` and `twine` installed:

```sh
python -m build
python -m twine check dist/*
python -m twine upload dist/*
```

Authenticate Twine with your PyPI API token when prompted. PyPI distributions are public, and anyone with a copy can decode the bundled text.

If the original handbook changes, refresh the bundled resource from this directory before building a new version:

```sh
python -c "import base64; from pathlib import Path; Path('src/bdav/bdav.txt.b64').write_bytes(base64.b64encode(Path('../maven/bdav.txt').read_bytes()))"
```
