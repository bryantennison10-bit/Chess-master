Add-Type -AssemblyName System.Drawing

$p = "online_chess_ui_all_elements new\06_main_wood_panel.png"
$img = [System.Drawing.Bitmap]::FromFile($p)
"Panel size: {0} x {1}" -f $img.Width, $img.Height
$cx = [int]($img.Width / 2)

for ($y = 0; $y -lt $img.Height; $y += 10) {
    $c = $img.GetPixel($cx, $y)
    if ($c.A -gt 200) {
        "Y={0}: R={1}, G={2}, B={3}" -f $y, $c.R, $c.G, $c.B
    }
}
$img.Dispose()
