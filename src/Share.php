<?php

declare(strict_types=1);

namespace Surface\Share;

use Surface\Native;
use Surface\NativeRequest;

final class Share
{
    public static function text(string $text): NativeRequest
    {
        return Native::request('share', 'text', ['text' => $text]);
    }
}
