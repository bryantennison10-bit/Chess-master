Add-Type -AssemblyName System.Drawing

$card = [System.Drawing.Bitmap]::FromFile("online_chess_ui_assets\07_game_card_2.png")

# Let's search inside the card for the buttons by analyzing vertical colors along centerline (x=508)
$centerX = [int]($card.Width / 2)
"Center X: $centerX, Total Height: {0}" -f $card.Height

for ($y = 150; $y -lt 1450; $y += 10) {
    $c = $card.GetPixel($centerX, $y)
    if ($c.A -gt 200) {
        "Y={0}: R={1}, G={2}, B={3}" -f $y, $c.R, $c.G, $c.B
    }
}

$card.Dispose()
