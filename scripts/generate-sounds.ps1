# Generates minimal placeholder WAV files for the game.
$ErrorActionPreference = "Stop"
$outDir = Join-Path $PSScriptRoot "..\src\main\resources\sounds"
New-Item -ItemType Directory -Force -Path $outDir | Out-Null

function Write-ToneWav($path, $freq, $durationMs, $volume = 0.3) {
    $sampleRate = 22050
    $samples = [int]($sampleRate * $durationMs / 1000)
    $data = New-Object byte[] ($samples * 2)
    for ($i = 0; $i -lt $samples; $i++) {
        $t = $i / $sampleRate
        $val = [int]([math]::Sin(2 * [math]::PI * $freq * $t) * 32767 * $volume)
        $data[$i * 2] = $val -band 0xFF
        $data[$i * 2 + 1] = ($val -shr 8) -band 0xFF
    }
    $stream = [System.IO.MemoryStream]::new()
    $writer = [System.IO.BinaryWriter]::new($stream)
    $writer.Write([char[]]"RIFF")
    $writer.Write([int](36 + $data.Length))
    $writer.Write([char[]]"WAVE")
    $writer.Write([char[]]"fmt ")
    $writer.Write([int]16)
    $writer.Write([int16]1)
    $writer.Write([int16]1)
    $writer.Write([int]$sampleRate)
    $writer.Write([int]($sampleRate * 2))
    $writer.Write([int16]2)
    $writer.Write([int16]16)
    $writer.Write([char[]]"data")
    $writer.Write([int]$data.Length)
    $writer.Write($data)
    [System.IO.File]::WriteAllBytes($path, $stream.ToArray())
    $writer.Close()
}

Write-ToneWav (Join-Path $outDir "move.wav") 440 80
Write-ToneWav (Join-Path $outDir "eat.wav") 180 150 0.45
Write-ToneWav (Join-Path $outDir "win.wav") 523 400 0.35
Write-Host "Sounds written to $outDir"
