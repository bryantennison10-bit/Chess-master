Add-Type -AssemblyName System.Drawing

$full = [System.Drawing.Bitmap]::FromFile("online_chess_ui_assets\00_full_online_chess_screen.png")
"Full Screen: {0} x {1}" -f $full.Width, $full.Height

$cx = [int]($full.Width / 2)
for ($y = 400; $y -lt 1400; $y += 5) {
    $c = $full.GetPixel($cx, $y)
    if ($c.R -gt 180 -and $c.G -gt 120 -and $c.B -lt 50) {
        "Gold border at Y={0}: R={1}, G={2}, B={3}" -f $y, $c.R, $c.G, $c.B
    }
}

$full.Dispose()
