Add-Type -AssemblyName System.Drawing

$card = [System.Drawing.Bitmap]::FromFile("app\src\main\res\drawable\card_online_game_2.png")
$W = $card.Width
$H = $card.Height

function GetButtonXBounds($y) {
    $left = 0
    $right = $W
    for ($x = 50; $x -lt 400; $x++) {
        $c = $card.GetPixel($x, $y)
        if ($c.R -gt 150 -or $c.G -gt 150 -or $c.B -gt 150) {
            $left = $x
            break
        }
    }
    for ($x = $W - 50; $x -gt 600; $x--) {
        $c = $card.GetPixel($x, $y)
        if ($c.R -gt 150 -or $c.G -gt 150 -or $c.B -gt 150) {
            $right = $x
            break
        }
    }
    return "$left to $right (Width=$($right - $left))"
}

"Create Button X: " + (GetButtonXBounds 600)
"Input Box X: " + (GetButtonXBounds 950)
"Join Button X: " + (GetButtonXBounds 1120)
"Quick Match X: " + (GetButtonXBounds 1280)

$card.Dispose()
