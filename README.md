<p align="center">
  <a href="https://github.com/SurfacePHP/surface"><img src="docs/banner.svg" alt="SurfacePHP Share" width="100%"></a>
</p>

<p align="center"><strong>Send text or private files to another app through the system share sheet.</strong></p>

<p align="center">
  <a href="https://packagist.org/packages/surfacephp/share"><img alt="Packagist downloads" src="https://img.shields.io/packagist/dt/surfacephp/share?style=flat-square&amp;logo=packagist"></a>
</p>

<p align="center">
  <a href="#installation">Installation</a> ·
  <a href="#usage">Usage</a> ·
  <a href="src/Share.php">PHP API</a> ·
  <a href="https://github.com/SurfacePHP/surface/blob/main/docs/plugins.md">Plugin guide</a> ·
  <a href="LICENSE">MIT</a> ·
  <a href="#sponsors">Sponsors</a>
</p>

## Installation

```sh
composer require surfacephp/share
```

Rebuild your app. [Platform support](https://github.com/SurfacePHP/surface/blob/main/docs/plugin-platforms.md)

## Usage

From a Share button, let the user choose where to send a link:

```php
use Surface\Share\Share;

$share = Share::text('https://github.com/SurfacePHP/surface');
```

<details>
<summary>API notes and limitations</summary>

Invoke from a Share button or other explicit user action. The method opens
Android's system chooser with an `ACTION_SEND` intent for `text/plain`. It
returns a `Surface\NativeRequest`; use `then()` for completion, or `poll()`
and `result()` without blocking the UI. A successful value of `true` means the chooser
was launched; it does not indicate whether the user shared or canceled.

`Share::files([$path, $otherPath])` accepts 1–32 absolute paths under the
Android app's files or cache directory. The chooser grants temporary read
access to the selected recipient. Keep files available until the recipient
has finished reading them. Android API 33+ requires no storage permission.

</details>

## Sponsors

**Fully funded by [Layeron](https://layeron.dev).** · [Open Collective](https://opencollective.com/surfacephp) · [Become a sponsor](https://github.com/SurfacePHP/surface#sponsors)


## Desktop support

Linux opens the default email composer via xdg-email with text or attachments. Windows opens a mailto draft for text or a Simple MAPI dialog for attachments (requires a compatible mail client). The user chooses the recipient and confirms sending. No delivery receipt.
