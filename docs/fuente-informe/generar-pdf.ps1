param([string]$Salida = (Join-Path $PSScriptRoot "..\informe.pdf"))
# Genera docs\informe.pdf a partir de informe.html con Microsoft Edge sin interfaz.
# Tambien actualiza los numeros de pagina del indice (indice.js, requiere Node.js):
# imprime, escribe los numeros y repite hasta que el indice ya no cambie.
# Uso (desde la carpeta del proyecto):
#   powershell -ExecutionPolicy Bypass -File docs\fuente-informe\generar-pdf.ps1

$html = Join-Path $PSScriptRoot "informe.html"
$indice = Join-Path $PSScriptRoot "indice.js"
$temporal = Join-Path $env:TEMP "informe-laberinto.pdf"
$perfil = Join-Path $env:TEMP "edge-headless-informe"

$edge = @("${env:ProgramFiles(x86)}\Microsoft\Edge\Application\msedge.exe",
          "$env:ProgramFiles\Microsoft\Edge\Application\msedge.exe") |
        Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $edge) { Write-Error "No se encontro Microsoft Edge."; exit 1 }
$node = Get-Command node -ErrorAction SilentlyContinue
if (-not $node) { Write-Error "No se encontro Node.js (node); hace falta para el indice."; exit 1 }

$url = ([Uri](Resolve-Path $html).Path).AbsoluteUri
$argumentos = @("--headless=new", "--disable-gpu", "--no-first-run", "--no-pdf-header-footer",
    "--generate-pdf-document-outline", "--virtual-time-budget=5000",
    "`"--user-data-dir=$perfil`"", "`"--print-to-pdf=$temporal`"", "`"$url`"")

$estable = $false
for ($vuelta = 1; $vuelta -le 3; $vuelta++) {
    if (Test-Path $temporal) { Remove-Item $temporal -Force }
    Start-Process -FilePath $edge -ArgumentList $argumentos -Wait -WindowStyle Hidden
    if (-not (Test-Path $temporal)) { Write-Error "Edge no genero el PDF."; exit 1 }
    $antes = (Get-FileHash $html).Hash
    $resultado = @(& $node.Source $indice $temporal $html)
    if ($resultado.Count -gt 0) { Write-Output $resultado[0] }
    if ((Get-FileHash $html).Hash -eq $antes) { $estable = $true; break }
    Write-Output "El indice cambio; se vuelve a imprimir (vuelta $vuelta)."
}
if (-not $estable) { Write-Warning "El indice siguio cambiando; revisa los numeros de pagina." }
Copy-Item $temporal $Salida -Force
Remove-Item $temporal -Force
Write-Output ("Listo: {0} ({1:N0} KB)" -f (Resolve-Path $Salida).Path, ((Get-Item $Salida).Length / 1KB))
