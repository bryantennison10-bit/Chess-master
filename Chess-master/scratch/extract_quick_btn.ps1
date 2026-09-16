Add-Type -AssemblyName System.Drawing

$card = [System.Drawing.Bitmap]::FromFile("online_chess_ui_assets\07_game_card_2.png")

# Let's inspect buttons:
# 1. CREATE GAME: starts ~ 550, ends ~ 685
# 2. INPUT BOX: starts ~ 915, ends ~ 1045
# 3. JOIN GAME: starts ~ 1055, ends ~ 1195
# 4. QUICK MATCH: starts ~ 1215, ends ~ 1355

# Let's find X boundaries for Quick Match at Y=1280
$y = 1280
$leftX = 0; $rightX = $card.Width
for ($x = 100; $x -lt 500; $x++) {
    $c = $card.GetPixel($x, $y)
    if ($c.G -gt 50 -and $c.R -lt 50) { $leftX = $x; break }
}
for ($x = $card.Width - 100; $x -gt 500; $x--) {
    $c = $card.GetPixel($x, $y)
    if ($c.G -gt 50 -and $c.R -lt 50) { $rightX = $x; break }
}

"Quick Match at Y=1280: Left=$leftX, Right=$rightX, Width={0}" -f ($rightX - $leftX)

# Now let's crop Quick Match button as an asset
$btnRect = [System.Drawing.Rectangle]::FromLTRB($leftX - 10, 1210, $rightX + 10, 1360)
$btnBmp = New-Object System.Drawing.Bitmap($btnRect.Width, $btnRect.Height)
$g = [System.Drawing.Graphics]::FromImage($btnBmp)
$g.DrawImage($card, 0, 0, $btnRect, [System.Drawing.GraphicsUnit]::Pixel)
$g.Dispose()

$btnBmp.Save("app\src\main\res\drawable\btn_online_quick_match.png", [System.Drawing.Imaging.ImageFormat]::Png)
$btnBmp.Dispose()
"Saved btn_online_quick_match.png with size: {0} x {1}" -f $btnRect.Width, $btnRect.Height

$card.Dispose()
