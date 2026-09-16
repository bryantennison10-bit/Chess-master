Add-Type -AssemblyName System.Drawing

$bCreate = [System.Drawing.Bitmap]::FromFile("app\src\main\res\drawable\btn_online_create.png")
"btn_online_create: {0} x {1}" -f $bCreate.Width, $bCreate.Height
$bCreate.Dispose()

$bJoin = [System.Drawing.Bitmap]::FromFile("app\src\main\res\drawable\btn_online_join.png")
"btn_online_join: {0} x {1}" -f $bJoin.Width, $bJoin.Height
$bJoin.Dispose()

$bQuick = [System.Drawing.Bitmap]::FromFile("app\src\main\res\drawable\btn_online_quick_match.png")
"btn_online_quick_match: {0} x {1}" -f $bQuick.Width, $bQuick.Height
$bQuick.Dispose()
