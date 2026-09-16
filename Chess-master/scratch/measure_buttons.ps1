Add-Type -AssemblyName System.Drawing

$card = [System.Drawing.Bitmap]::FromFile("online_chess_ui_assets\07_game_card_2.png")
$cx = 508

# Check button heights:
# Create button: starts ~ 554
for ($y = 554; $y -lt 720; $y++) {
    $c = $card.GetPixel($cx, $y)
    if ($c.G -lt 60 -and $c.R -lt 50) {
        "Create button ends at Y={0}" -f $y
        break
    }
}

# Input box: starts ~ 900
for ($y = 900; $y -lt 1050; $y++) {
    $c = $card.GetPixel($cx, $y)
    if ($c.B -gt 150) {
        "Input box ends at Y={0}" -f $y
        break
    }
}

# Join button: starts ~ 1060
for ($y = 1060; $y -lt 1210; $y++) {
    $c = $card.GetPixel($cx, $y)
    if ($c.B -lt 60 -and $c.G -lt 60) {
        "Join button ends at Y={0}" -f $y
        break
    }
}

# Quick match: starts ~ 1218
for ($y = 1218; $y -lt 1370; $y++) {
    $c = $card.GetPixel($cx, $y)
    if ($c.G -lt 60 -and $c.R -lt 50) {
        "Quick match ends at Y={0}" -f $y
        break
    }
}

$card.Dispose()
