Add-Type -AssemblyName System.Drawing

$mockup = [System.Drawing.Bitmap]::FromFile("C:\Users\MSI\.gemini\antigravity\brain\68a19e23-4b7c-4aa3-9cd6-3608a28f2df7\.user_uploaded\media_1789540988437.png")
$W = $mockup.Width
$H = $mockup.Height
"Mockup size: $W x $H"

# Find inner screen area:
# Top wood header has warm brown/gold color
# Find top-left of wood header inside phone
for ($y = 50; $y -lt 150; $y++) {
    for ($x = 100; $x -lt 250; $x++) {
        $c = $mockup.GetPixel($x, $y)
        # Check for wood header top border (gold or wood)
        if ($c.R -gt 100 -and $c.G -gt 50 -and $c.B -lt 30) {
            "First wood header pixel found at: X=$x, Y=$y (R=$($c.R), G=$($c.G), B=$($c.B))"
            break
        }
    }
    if ($x -lt 250) { break }
}

$mockup.Dispose()
