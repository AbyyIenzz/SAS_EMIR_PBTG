param(
    [Parameter(Mandatory = $true)][string]$Nama,
    [int]$Jeda = 5,
    [switch]$LayarPenuh
)

Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Runtime.InteropServices;

public class Win32 {
    [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr hWnd, out RECT rect);
    [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();

    [StructLayout(LayoutKind.Sequential)]
    public struct RECT {
        public int Left;
        public int Top;
        public int Right;
        public int Bottom;
    }
}
"@

[Win32]::SetProcessDPIAware() | Out-Null

$folder = Join-Path $PSScriptRoot "..\docs\bukti"
if (-not (Test-Path -LiteralPath $folder)) {
    New-Item -ItemType Directory -Path $folder -Force | Out-Null
}

if ($Nama -notmatch '\.png$') {
    $Nama = "$Nama.png"
}
$path = Join-Path $folder $Nama

Write-Host "Fokuskan jendela aplikasi. Screenshot diambil dalam $Jeda detik..." -ForegroundColor Yellow
Start-Sleep -Seconds $Jeda

if ($LayarPenuh) {
    $bounds = [System.Windows.Forms.SystemInformation]::VirtualScreen
    $bitmap = New-Object System.Drawing.Bitmap $bounds.Width, $bounds.Height
    $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
    $graphics.CopyFromScreen($bounds.Location, [System.Drawing.Point]::Empty, $bounds.Size)
} else {
    $handle = [Win32]::GetForegroundWindow()
    $rect = [Win32+RECT]::new()
    [Win32]::GetWindowRect($handle, [ref]$rect) | Out-Null
    $width = $rect.Right - $rect.Left
    $height = $rect.Bottom - $rect.Top
    if ($width -le 0 -or $height -le 0) {
        throw "Jendela aktif tidak terdeteksi. Coba jalankan dengan -LayarPenuh."
    }
    $bitmap = New-Object System.Drawing.Bitmap $width, $height
    $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
    $graphics.CopyFromScreen($rect.Left, $rect.Top, 0, 0, $bitmap.Size)
}

$graphics.Dispose()
$bitmap.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
$bitmap.Dispose()

Write-Host "Tersimpan: $path" -ForegroundColor Green
