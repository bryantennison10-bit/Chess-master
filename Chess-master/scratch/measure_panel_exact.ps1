Add-Type -AssemblyName System.Drawing

$p = "online_chess_ui_all_elements new\06_main_wood_panel.png"
$img = [System.Drawing.Bitmap]::FromFile($p)
$cx = [int]($img.Width / 2)

# Detailed Y scan:
# 1. Create Button: green area ~ 130 to 230
for ($y = 120; $y -lt 240; $y++) {
    $c = $img.GetPixel($cx, $y)
    if ($c.G -gt 90 -and $c.R -lt 50) {
        "Create Button starts at Y=$y"
        break
    }
}
for ($y = 235; $y -gt 150; $y--) {
    $c = $img.GetPixel($cx, $y)
    if ($c.G -gt 70 -and $c.R -lt 50) {
        "Create Button ends at Y=$y"
        break
    }
}

# 2. Input Box: dark area ~ 400 to 500
for ($y = 380; $y -lt 430; $y++) {
    $c = $img.GetPixel($cx, $y)
    if ($c.R -lt 30 -and $c.G -lt 30 -and $c.B -lt 30) {
        "Input Box starts at Y=$y"
        break
    }
}
for ($y = 510; $y -gt 450; $y--) {
    $c = $img.GetPixel($cx, $y)
    if ($c.R -lt 30 -and $c.G -lt 30 -and $c.B -lt 30) {
        "Input Box ends at Y=$y"
        break
    }
}

# 3. Join Button: blue area ~ 530 to 620
for ($y = 515; $y -lt 560; $y++) {
    $c = $img.GetPixel($cx, $y)
    if ($c.B -gt 150 -and $c.R -lt 50) {
        "Join Button starts at Y=$y"
        break
    }
}
for ($y = 625; $y -gt 570; $y--) {
    $c = $img.GetPixel($cx, $y)
    if ($c.B -gt 100 -and $c.R -lt 50) {
        "Join Button ends at Y=$y"
        break
    }
}

# 4. Quick Match Button: green area ~ 630 to 715
for ($y = 625; $y -lt 670; $y++) {
    $c = $img.GetPixel($cx, $y)
    if ($c.G -gt 100 -and $c.R -lt 50) {
        "Quick Match Button starts at Y=$y"
        break
    }
}
for ($y = 719; $y -gt 660; $y--) {
    $c = $img.GetPixel($cx, $y)
    if ($c.G -gt 50 -and $c.R -lt 50) {
        "Quick Match Button ends at Y=$y"
        break
    }
}

# Horizontal bounds for buttons (X bounds)
$yTest = 180
$leftX = 0; $rightX = 0
for ($x = 10; $x -lt 200; $x++) {
    $c = $img.GetPixel($x, $yTest)
    if ($c.G -gt 80 -and $c.R -lt 50) { $leftX = $x; break }
}
for ($x = $img.Width - 10; $x -gt 400; $x--) {
    $c = $img.GetPixel($x, $yTest)
    if ($c.G -gt 80 -and $c.R -lt 50) { $rightX = $x; break }
}
"Button X range: Left=$leftX, Right=$rightX, Width=$($rightX - $leftX)"

$img.Dispose()
