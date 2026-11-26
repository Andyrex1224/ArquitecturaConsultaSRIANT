# Detiene los tres servicios.
foreach ($puerto in 8080, 8081, 8082) {
  $conexion = Get-NetTCPConnection -LocalPort $puerto -State Listen -ErrorAction SilentlyContinue
  if ($conexion) {
    Stop-Process -Id $conexion.OwningProcess -Force
    Write-Host "Servicio del puerto $puerto detenido."
  }
}
