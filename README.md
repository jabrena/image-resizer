# Image Resizer

A CLI tool designed to resize images in `.png`, `.jpg`, and `.jpeg` format.

## Usage

```bash
image-resizer --input <input-image> [--output <output-image> | --overwrite] (--width <pixels> | --height <pixels>) [--quality <0.0-1.0>]
```

## Options

| Option | Required | Description |
| --- | --- | --- |
| `-i`, `--input` | Yes | Input `.png`, `.jpg`, or `.jpeg` file. |
| `-o`, `--output` | No | Output `.png`, `.jpg`, or `.jpeg` file. Defaults to `<input-name>-new.<extension>`. |
| `--overwrite` | No | Overwrite the input file by using `--input` as the output path. Cannot be used with `--output`. |
| `-W`, `--width` | Exactly one dimension required | Target width in pixels. Cannot be used with `--height`. |
| `-H`, `--height` | Exactly one dimension required | Target height in pixels. Cannot be used with `--width`. |
| `-q`, `--quality` | No | JPEG output quality from `0.0` to `1.0`. Ignored for PNG output. Defaults to `0.85`. |
| `-h`, `--help` | No | Show CLI help. |
| `-V`, `--version` | No | Show CLI version. |

## Run With JBang

Install JBang with SDKMAN:

```bash
sdk install jbang
```

Useful JBang maintenance commands:

```bash
jbang trust list
jbang cache clear
jbang catalog list jabrena
```

Run the CLI from the `jabrena` JBang catalog:

```bash
jbang image-resizer@jabrena \
  --input the-first-pr.png \
  --width 600
```

Show the CLI help:

```bash
jbang image-resizer@jabrena --help
```

## Examples

Resize a PNG image:

```bash
image-resizer \
  --input image.png \
  --width 800
```

Resize a PNG image by width and preserve the source aspect ratio:

```bash
jbang image-resizer@jabrena \
  --input the-first-pr.png \
  --width 600
```

Resize a JPEG image with custom quality:

```bash
image-resizer \
  --input photo.jpg \
  --output resized.jpg \
  --width 1200 \
  --quality 0.9
```

Use short options:

```bash
image-resizer -i photo.jpeg -o resized.jpeg -W 640 -q 0.75
```

Overwrite the input file:

```bash
image-resizer \
  --input photo.png \
  --width 800 \
  --overwrite
```

Run the packaged CLI:

```bash
./mvnw package
java -jar target/image-resizer-0.2.0.jar --help
```

## Notes

- If `--output` is omitted, the output file is created beside the input file with `-new` before the original extension, for example `photo.png` becomes `photo-new.png`.
- If `--overwrite` is used, the resized image is written to the input path. Do not use it with `--output`.
- Exactly one of width or height must be provided.
- Provided width and height values must be greater than zero.
- The missing dimension is calculated from the source aspect ratio.
- JPEG quality must be between `0.0` and `1.0`; PNG output ignores this option.
- PNG output keeps an alpha channel.
- JPEG output uses a white background because JPEG does not support transparency.
- Hexagonal architecture boundaries are guarded with ArchUnit tests.
