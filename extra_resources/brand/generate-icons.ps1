$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$root = (Get-Location).Path
$source = [System.Drawing.Image]::FromFile((Join-Path $root 'extra_resources/brand/mini-erp-chatgpt.png'))

function New-BrandIconBitmap([int]$Size, [bool]$Adaptive) {
    $bitmap = [System.Drawing.Bitmap]::new($Size, $Size, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
    try {
        $graphics.Clear([System.Drawing.Color]::Transparent)
        $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
        $graphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
        $target = if ($Adaptive) { [int]($Size * 0.66) } else { $Size }
        $offset = [int](($Size - $target) / 2)
        # Crop the symbol from the original without the wordmark below it.
        $destination = [System.Drawing.Rectangle]::new($offset, $offset, $target, [int]($target * 585 / 640))
        $graphics.DrawImage($source, $destination, 448, 72, 640, 585, [System.Drawing.GraphicsUnit]::Pixel)
    } finally { $graphics.Dispose() }
    return $bitmap
}

function Save-BrandIconBitmap([int]$Size, [bool]$Adaptive, [string[]]$Paths) {
    $bitmap = New-BrandIconBitmap $Size $Adaptive
    try {
        foreach ($path in $Paths) {
            $bitmap.Save((Join-Path $root $path), [System.Drawing.Imaging.ImageFormat]::Png)
        }
    } finally { $bitmap.Dispose() }
}

try {
    Save-BrandIconBitmap 512 $false @(
        'composeApp/src/commonMain/composeResources/drawable/mini_erp_symbol.png',
        'composeApp/src/androidMain/res/drawable-nodpi/mini_erp_symbol.png',
        'composeApp/src/jvmMain/resources/logo.png'
    )
    Save-BrandIconBitmap 432 $true @('composeApp/src/androidMain/res/drawable-nodpi/mini_erp_foreground.png')
    $sizes = @{mdpi=48; hdpi=72; xhdpi=96; xxhdpi=144; xxxhdpi=192}
    foreach ($density in $sizes.Keys) {
        $directory = "composeApp/src/androidMain/res/mipmap-$density"
        Save-BrandIconBitmap $sizes[$density] $false @("$directory/ic_launcher.png", "$directory/ic_launcher_round.png")
    }

    $images = @()
    foreach ($size in @(16, 32, 48, 64, 128, 256)) {
        $bitmap = New-BrandIconBitmap $size $false
        $memory = [System.IO.MemoryStream]::new()
        try {
            $bitmap.Save($memory, [System.Drawing.Imaging.ImageFormat]::Png)
            $images += @{Size=$size; Bytes=$memory.ToArray()}
        } finally { $memory.Dispose(); $bitmap.Dispose() }
    }
    $file = [System.IO.File]::Create((Join-Path $root 'composeApp/src/jvmMain/resources/mini-erp.ico'))
    $writer = [System.IO.BinaryWriter]::new($file)
    try {
        $writer.Write([uint16]0)
        $writer.Write([uint16]1)
        $writer.Write([uint16]$images.Count)
        $offset = 6 + 16 * $images.Count
        foreach ($item in $images) {
            $dimension = if ($item.Size -eq 256) { 0 } else { $item.Size }
            $writer.Write([byte]$dimension)
            $writer.Write([byte]$dimension)
            $writer.Write([byte]0)
            $writer.Write([byte]0)
            $writer.Write([uint16]1)
            $writer.Write([uint16]32)
            $writer.Write([uint32]$item.Bytes.Length)
            $writer.Write([uint32]$offset)
            $offset += $item.Bytes.Length
        }
        foreach ($item in $images) { $writer.Write([byte[]]$item.Bytes) }
    } finally { $writer.Dispose(); $file.Dispose() }
} finally { $source.Dispose() }
