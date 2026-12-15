# StageDesk Handbook source

The source of *Theatrical: StageDesk Handbook*. The website publishes the PDF as
`Theatrical-StageDesk-Handbook.pdf`; it is built on every deploy and never committed.

## Layout

| Path | What it is |
| --- | --- |
| `chapters/NN-name.html` | One HTML fragment per chapter, assembled in file name order |
| `handbook.css` | Page size, fonts and styles |
| `cover.html`, `cover.css`, `images/` | The cover page |
| `build.py` | Puts together the cover, table of contents, chapter numbers and the PDF print |

Images are shared with the wiki: use `../../images/wiki/...` or `../../images/...` from a chapter.

## Edit

A chapter starts with one `<h1>` and uses `<h2>` for sections and `<h3>` for single items.
`h1` and `h2` appear in the table of contents. Do not number headings; the build does that.
Useful classes: `<pre class="cmd">` for command lines, `<div class="note">`, `<div class="warn">`.
When a feature changes, update the handbook together with `docs/guide`.

## Rebuild

You need Python 3 and Google Chrome or Chromium.

```sh
pip install --require-hashes -r docs/handbook/requirements.txt
python3 docs/handbook/build.py                  # docs/handbook/build/Theatrical-StageDesk-Handbook.pdf
python3 docs/handbook/build.py ~/Theatrical-StageDesk-Handbook.pdf   # or any other output path
```

If the browser is not found, set `CHROME` to its path.
