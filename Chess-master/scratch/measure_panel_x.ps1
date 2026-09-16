Add-Type -AssemblyName System.Drawing

$p = "online_chess_ui_all_elements new\06_main_wood_panel.png"
$img = [System.Drawing.Bitmap]::FromFile($p)
$cx = [int]($img.Width / 2)

for ($x = 0; $x -lt $img.Width; $x += 10) {
    $c = $img.GetPixel($x, 100)
    if ($c.A -gt 200) {
        "X={0}: R={1}, G={2}, B={3}" -f $x, $c.R, $c.G, $c.B
    }
}
$img.Dispose()
