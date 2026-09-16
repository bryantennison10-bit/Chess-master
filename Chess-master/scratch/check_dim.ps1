Add-Type -AssemblyName System.Drawing
$f1 = "app\src\main\res\drawable\online_lobby_bg_clean.png"
$f2 = "online_chess_ui_assets\07_game_card_2.png"
$b1 = New-Object System.Drawing.Bitmap($f1)
$b2 = New-Object System.Drawing.Bitmap($f2)
"BG: {0} x {1}" -f $b1.Width, $b1.Height
"Card2: {0} x {1}" -f $b2.Width, $b2.Height
$b1.Dispose()
$b2.Dispose()
