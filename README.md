# SurfacePHP Share

MIT-licensed, optional Android text and file sharing plugin.

```sh
composer require surfacephp/share
```

```php
use Surface\Share\Share;

$request = Share::text('Hello from SurfacePHP!');
```

Invoke from a Share button or other explicit user action. The method opens
Android's system chooser with an `ACTION_SEND` intent for `text/plain`. It
returns a `Surface\NativeRequest`; use `then()` for completion, or `poll()`
and `result()` without blocking the UI. A successful value of `true` means the chooser
was launched; it does not indicate whether the user shared or canceled.

`Share::files([$path, $otherPath])` accepts 1–32 absolute paths under the
Android app's files or cache directory. The chooser grants temporary read
access to the selected recipient. Keep files available until the recipient
has finished reading them. Android API 33+ requires no storage permission.
