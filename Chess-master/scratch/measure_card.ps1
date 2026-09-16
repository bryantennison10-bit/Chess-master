Add-Type -AssemblyName System.Drawing

$card = [System.Drawing.Bitmap]::FromFile("online_chess_ui_assets\07_game_card_2.png")
$cx = 508

# Top border of outer card:
for ($y = 100; $y -lt 300; $y++) {
    $c = $card.GetPixel($cx, $y)
    if ($c.R -gt 200 -and $c.G -gt 150 -and $c.B -gt 150) {
        "Top border at Y={0}: R={1}, G={2}, B={3}" -f $y, $c.R, $c.G, $c.B
        break
    }
}

# Inner card top border (above NAYA GAME BANAO):
for ($y = 350; $y -lt 450; $y++) {
    $c = $card.GetPixel($cx, $y)
    if ($c.R -gt 180 -and $c.G -gt 120 -and $c.B -lt 50) {
        "Inner top border at Y={0}: R={1}, G={2}, B={3}" -f $y, $c.R, $c.G, $c.B
        break
    }
}

# CREATE GAME button:
for ($y = 500; $y -lt 600; $y++) {
    $c = $card.GetPixel($cx, $y)
    if ($c.G -gt 100 -and $c.R -lt 50) {
        "Create button starts at Y={0}: R={1}, G={2}, B={3}" -f $y, $c.R, $c.G, $c.B
        break
    }
}

# Middle divider:
for ($y = 720; $y -lt 800; $y++) {
    $c = $card.GetPixel($cx, $y)
    if ($c.R -gt 200 -and $c.G -gt 150) {
        "Middle divider at Y={0}: R={1}, G={2}, B={3}" -f $y, $c.R, $c.G, $c.B
        break
    }
}

# Input box:
for ($y = 900; $y -lt 960; $y++) {
    $c = $card.GetPixel($cx, $y)
    if ($c.R -lt 50 -and $c.G -lt 50 -and $c.B -lt 50) {
        "Input box starts at Y={0}: R={1}, G={2}, B={3}" -f $y, $c.R, $c.G, $c.B
        break
    }
}

# JOIN GAME button:
for ($y = 1040; $y -lt 1100; $y++) {
    $c = $card.GetPixel($cx, $y)
    if ($c.B -gt 150 -and $c.R -lt 50) {
        "Join button starts at Y={0}: R={1}, G={2}, B={3}" -f $y, $c.R, $c.G, $c.B
        break
    }
}

# QUICK MATCH button:
for ($y = 1200; $y -lt 1260; $y++) {
    $c = $card.GetPixel($cx, $y)
    if ($c.G -gt 100 -and $c.R -lt 50) {
        "Quick Match button starts at Y={0}: R={1}, G={2}, B={3}" -f $y, $c.R, $c.G, $c.B
        break
    }
}

# Bottom border of outer card:
for ($y = 1430; $y -gt 1380; $y--) {
    $c = $card.GetPixel($cx, $y)
    if ($c.R -gt 180 -and $c.G -gt 120 -and $c.B -lt 50) {
        "Bottom border at Y={0}: R={1}, G={2}, B={3}" -f $y, $c.R, $c.G, $c.B
        break
    }
}

$card.Dispose()
