# Inicia todo el sistema.
#   .\iniciar.ps1           -> ANT real
#   .\iniciar.ps1 -Demo     -> ANT simulada
#   .\iniciar.ps1 -Compilar -> vuelve a compilar
param([switch]$Demo, [switch]$Compilar)

$ErrorActionPreference = 'Stop'
$raiz = $PSScriptRoot
Set-Location $raiz

$jars = @(
  @{ Nombre = 'Microservicio SRI'; Jar = 'microservicio-sri\target\microservicio-sri.jar'; Puerto = 8081 },
  @{ Nombre = 'Microservicio ANT'; Jar = 'microservicio-ant\target\microservicio-ant.jar'; Puerto = 8082 },
  @{ Nombre = 'APP Backend';       Jar = 'app-backend\target\app-backend.jar';             Puerto = 8080 }
)

if ($Compilar -or ($jars | Where-Object { -not (Test-Path $_.Jar) })) {
  Write-Host 'Compilando el proyecto (la primera vez descarga dependencias)...' -ForegroundColor Cyan
  & "$raiz\mvnw.cmd" -q -B package -DskipTests
  if ($LASTEXITCODE -ne 0) { throw 'La compilacion fallo.' }
}

foreach ($s in $jars) {
  if (Get-NetTCPConnection -LocalPort $s.Puerto -State Listen -ErrorAction SilentlyContinue) {
    Write-Host "$($s.Nombre): el puerto $($s.Puerto) ya esta en uso (se asume que ya esta iniciado)." -ForegroundColor Yellow
    continue
  }
  $argumentos = @('-jar', "`"$raiz\$($s.Jar)`"")
  if ($Demo -and $s.Puerto -eq 8082) { $argumentos += '--spring.profiles.active=demo' }
  Start-Process -FilePath 'java' -ArgumentList $argumentos -WorkingDirectory $raiz
  Write-Host "$($s.Nombre) iniciando en http://localhost:$($s.Puerto)" -ForegroundColor Green
}

Write-Host 'Esperando al APP Backend...'
for ($i = 0; $i -lt 60; $i++) {
  try { Invoke-RestMethod 'http://localhost:8080/api/consultas/estado' -TimeoutSec 3 | Out-Null; break } catch { Start-Sleep 1 }
}
Start-Process 'http://localhost:8080'
Write-Host 'Listo: http://localhost:8080' -ForegroundColor Green
if ($Demo) { Write-Host 'Modo DEMO: la ANT es simulada y falla el 50% de las veces.' -ForegroundColor Yellow }
