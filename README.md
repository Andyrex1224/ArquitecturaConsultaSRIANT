# Consultas SRI y ANT

## Requisito

- Java 21 o superior.

## Cómo ejecutar

1. Abre **PowerShell** en esta carpeta.
2. Escribe:

   ```powershell
   powershell -ExecutionPolicy Bypass -File .\iniciar.ps1
   ```

   Si la web de la ANT está caída, usa el modo demo:

   ```powershell
   powershell -ExecutionPolicy Bypass -File .\iniciar.ps1 -Demo
   ```

3. Espera a que se abra el navegador en **http://localhost:8080**.
   No cierres las 3 ventanas negras que aparecen.

## Cómo detener

```powershell
powershell -ExecutionPolicy Bypass -File .\detener.ps1
```

## Datos de prueba

- RUC: `1701529958001`
- Placa: `GSA2020`
