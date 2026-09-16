Add-Type -AssemblyName System.Drawing

$dir = "online_chess_ui_all_elements new"
Get-ChildItem -Path $dir -Filter "*.png" | ForEach-Object {
    $img = New-Object System.Drawing.Bitmap($_.FullName)
    "{0,-30} : {1,5} x {2,-5}" -f $_.Name, $img.Width, $img.Height
    $img.Dispose()
}
