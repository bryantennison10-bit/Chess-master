Add-Type -AssemblyName System.Drawing

$mockup = [System.Drawing.Bitmap]::FromFile("C:\Users\MSI\.gemini\antigravity\brain\68a19e23-4b7c-4aa3-9cd6-3608a28f2df7\.user_uploaded\media_1789540988437.png")
"Mockup Size: {0} x {1}" -f $mockup.Width, $mockup.Height

# Find the inner phone screen boundaries in the mockup image
# Look for top of screen (black status bar area inside phone bezel)
# Around X=340 (center)
$cx = [int]($mockup.Width / 2)
for ($y = 20; $y -lt 200; $y++) {
    $c = $mockup.GetPixel($cx, $y)
    # The phone bezel is dark/black, but screen starts with status bar or wood header
    # Let's inspect colors along center Y
}

# Let's crop just the phone screen
# In the mockup, the screen seems to be from ~ (120, 45) to (570, 930) approx
# Let's scan along Y=500 for left and right edges of the phone screen
$y = 500
$leftX = 0; $rightX = 0
for ($x = 50; $x -lt 300; $x++) {
    $c = $mockup.GetPixel($x, $y)
    # Background outside phone is completely black R=0,G=0,B=0 or bezel
    if ($c.R -gt 5 -or $c.G -gt 5 -or $c.B -gt 5) {
        # Screen pixel
        if ($leftX -eq 0) { $leftX = $x }
    }
}
"Left screen edge at Y=500: $leftX"

$mockup.Dispose()
