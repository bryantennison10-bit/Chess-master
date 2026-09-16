Add-Type -AssemblyName System.Drawing

$b1 = New-Object System.Drawing.Bitmap("online_chess_ui_assets\01_top_wood_header.png")
$b17 = New-Object System.Drawing.Bitmap("online_chess_ui_assets\17_bottom_chess_scene.png")
"Header: {0} x {1}" -f $b1.Width, $b1.Height
"Bottom: {0} x {1}" -f $b17.Width, $b17.Height
$b1.Dispose()
$b17.Dispose()
