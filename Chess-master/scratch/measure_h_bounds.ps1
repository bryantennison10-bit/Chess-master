Add-Type -AssemblyName System.Drawing

$card = [System.Drawing.Bitmap]::FromFile("app\src\main\res\drawable\card_online_game_2.png")
$W = $card.Width
$H = $card.Height
"Image Size: $W x $H"

# Find inner card bounds at Y=500
$y = 500
for ($x = 50; $x -lt 300; $x++) {
    $c = $card.GetPixel($x, $y)
    if ($c.R -gt 200 -and $c.G -gt 150) {
        "Inner card left at Y=500: $x"
        break
    }
}
for ($x = $W - 50; $x -gt 700; $x--) {
    $c = $card.GetPixel($x, $y)
    if ($c.R -gt 200 -and $c.G -gt 150) {
        "Inner card right at Y=500: $x"
        break
    }
}

# Outer card bounds at Y=300
$y = 300
for ($x = 20; $x -lt 200; $x++) {
    $c = $card.GetPixel($x, $y)
    if ($c.R -gt 180 -and $c.G -gt 120) {
        "Outer card left at Y=300: $x"
        break
    }
}
for ($x = $W - 20; $x -gt 800; $x--) {
    $c = $card.GetPixel($x, $y)
    if ($c.R -gt 180 -and $c.G -gt 120) {
        "Outer card right at Y=300: $x"
        break
    }
}

$card.Dispose()
