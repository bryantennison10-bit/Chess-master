Add-Type -AssemblyName System.Drawing
$b = New-Object System.Drawing.Bitmap("online_chess_ui_assets\07_game_card_2.png")
"Width: {0}, Height: {1}" -f $b.Width, $b.Height

# Let's inspect rows/columns with non-transparent pixels to find the card bounds
$minX = $b.Width; $maxX = 0; $minY = $b.Height; $maxY = 0
for ($y = 0; $y -lt $b.Height; $y += 5) {
    for ($x = 0; $x -lt $b.Width; $x += 5) {
        $c = $b.GetPixel($x, $y)
        if ($c.A -gt 20) {
            if ($x -lt $minX) { $minX = $x }
            if ($x -gt $maxX) { $maxX = $x }
            if ($y -lt $minY) { $minY = $y }
            if ($y -gt $maxY) { $maxY = $y }
        }
    }
}
"Card Bounding Box: Left={0}, Top={1}, Right={2}, Bottom={3}" -f $minX, $minY, $maxX, $maxY
"Card Size: Width={0}, Height={1}" -f ($maxX - $minX), ($maxY - $minY)
$b.Dispose()
