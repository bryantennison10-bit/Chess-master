Add-Type -AssemblyName System.Drawing

$cleanBgPath = "app\src\main\res\drawable\online_lobby_bg_clean.png"
$card2Path = "online_chess_ui_assets\07_game_card_2.png"

$bg = [System.Drawing.Bitmap]::FromFile($cleanBgPath)
$card = [System.Drawing.Bitmap]::FromFile($card2Path)

# We want to compose card into bg
# Card bounding box in card2 image is: Left=65, Top=165, Right=950, Bottom=1415
# Let's crop exactly the card (with border) from card2
$cardRect = [System.Drawing.Rectangle]::FromLTRB(60, 160, 955, 1420)
$croppedCard = New-Object System.Drawing.Bitmap($cardRect.Width, $cardRect.Height)
$gCrop = [System.Drawing.Graphics]::FromImage($croppedCard)
$gCrop.DrawImage($card, 0, 0, $cardRect, [System.Drawing.GraphicsUnit]::Pixel)
$gCrop.Dispose()

"Cropped Card Size: {0} x {1}" -f $croppedCard.Width, $croppedCard.Height
"BG Size: {0} x {1}" -f $bg.Width, $bg.Height

# Original card on bg was located at:
# Left ~ 105 (out of 941, ~ 11.2%), Width ~ 730 (~ 77.6%), Top ~ 535 (~ 32%)
# Let's check original card position in 00_full_online_chess_screen.png

$card.Dispose()
$bg.Dispose()
$croppedCard.Dispose()
