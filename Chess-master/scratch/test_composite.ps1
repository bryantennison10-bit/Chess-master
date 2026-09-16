Add-Type -AssemblyName System.Drawing

$cleanBg = [System.Drawing.Bitmap]::FromFile("app\src\main\res\drawable\online_lobby_bg_clean.png")
$card = [System.Drawing.Bitmap]::FromFile("online_chess_ui_assets\07_game_card_2.png")

"Clean BG: {0} x {1}" -f $cleanBg.Width, $cleanBg.Height
"Card 2: {0} x {1}" -f $card.Width, $card.Height

# The card in 07_game_card_2 has card outer border at: Left=60, Top=160, Right=955, Bottom=1420 (Width=895, Height=1260)
# But wait! Look at the top of 07_game_card_2:
# It includes "Online Chess" and "Room Code se dosto ke sath connect karke khelo" inside the card!
# Let's inspect where the wood card outer edge actually starts:
# At X=508, Top=175 is the top golden border of the outer card!
# Bottom=1415 is the bottom golden border of the outer card!
# Left=60 is left border, Right=955 is right border.

# In the clean BG (941 x 1672):
# Top bar ends at ~ Y=150.
# The title "Online Chess" in original BG was at Y=210 to Y=320.
# The original card was from Y=535 to Y=1235 (Height=700).
# In 07_game_card_2, the card is taller (it includes the title AND 3 buttons!).
# Let's see if 07_game_card_2 has transparent background around the card.
$cCorner = $card.GetPixel(10, 10)
"Corner pixel A={0}, R={1}, G={2}, B={3}" -f $cCorner.A, $cCorner.R, $cCorner.G, $cCorner.B

$card.Dispose()
$cleanBg.Dispose()
