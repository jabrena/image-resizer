# Image Resizer

A CLI tool designed to resize images in `.png`, `.jpg`, and `.jpeg` format.

The project uses a small Hexagonal Architecture layout:

- `domain`: format and size value objects.
- `application.port.in`: inbound use case contract and command.
- `application.port.out`: outbound image reading, scaling, and writing ports.
- `application.service`: use case orchestration.
- `adapter.in.picocli`: CLI driving adapter.
- `adapter.out.imageio`: ImageIO/AWT driven adapters.
- `ImageResizerApplication`: composition root and main entry point.

## Usage

```bash
image-resizer --input <input-image> --output <output-image> --width <pixels> --height <pixels> [--quality <0.0-1.0>]
```

## Options

| Option | Required | Description |
| --- | --- | --- |
| `-i`, `--input` | Yes | Input `.png`, `.jpg`, or `.jpeg` file. |
| `-o`, `--output` | Yes | Output `.png`, `.jpg`, or `.jpeg` file. |
| `-W`, `--width` | Yes | Target width in pixels. |
| `-H`, `--height` | Yes | Target height in pixels. |
| `-q`, `--quality` | No | JPEG output quality from `0.0` to `1.0`. Ignored for PNG output. Defaults to `0.85`. |
| `-h`, `--help` | No | Show CLI help. |
| `-V`, `--version` | No | Show CLI version. |

## Examples

Resize a PNG image:

```bash
image-resizer \
  --input image.png \
  --output resized.png \
  --width 800 \
  --height 600
```

Resize a JPEG image with custom quality:

```bash
image-resizer \
  --input photo.jpg \
  --output resized.jpg \
  --width 1200 \
  --height 800 \
  --quality 0.9
```

Use short options:

```bash
image-resizer -i photo.jpeg -o resized.jpeg -W 640 -H 480 -q 0.75
```

Run the packaged CLI:

```bash
./mvnw package
java -jar target/image-resizer-0.1.0-all.jar --help
```

## Notes

- Width and height must be greater than zero.
- JPEG quality must be between `0.0` and `1.0`; PNG output ignores this option.
- PNG output keeps an alpha channel.
- JPEG output uses a white background because JPEG does not support transparency.
- Hexagonal architecture boundaries are guarded with ArchUnit tests.
