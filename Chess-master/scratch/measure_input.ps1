Add-Type -AssemblyName System.Drawing

$card = [System.Drawing.Bitmap]::FromFile("online_chess_ui_assets\07_game_card_2.png")
$cx = 508

for ($y = 870; $y -lt 1060; $y += 5) {
    $c = $card.GetPixel($cx, $y)
    "Y={0}: R={1}, G={2}, B={3}" -f $y, $c.R, $c.G, $c.B
}

$card.Dispose()
