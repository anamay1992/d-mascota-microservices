# D Mascota · Sistema de citas veterinarias con microservicios

Proyecto con dos microservicios Spring Boot (Java 21), una base MySQL para cada uno y un frontend en HTML y JS.

| Servicio | Puerto local | Base de datos | Rutas |
|---|---|---|---|
| clientes-mascotas-service | 8081 | db_clientes_mascotas | `/api/clientes`, `/api/mascotas` |
| citas-service | 8082 | db_citas | `/api/citas` (consulta a clientes por HTTP) |
| frontend | archivo local o nginx | | `frontend/index.html` (usuario admin / 1234) |

## Correr en local

1. Tener MySQL encendido en `localhost:3306` (usuario root). Las bases y las tablas se crean solas.
2. Doble clic en `levantar.bat`. Levanta clientes (8081), espera a que responda, levanta citas (8082) y abre la página.
3. Pruebas automáticas (29): `bash pruebas-api.sh`

## En la nube (Railway)

- Página: https://frontend-production-3f5b7e1d.up.railway.app
- Clientes: https://clientes-mascotas-service-production.up.railway.app
- Citas: https://citas-service-production-c4b9c25c.up.railway.app

Cada servicio se construye desde su propio `Dockerfile`. Las credenciales de la base van como variables de entorno en Railway, no en el repositorio. Para probar la nube:

```
bash pruebas-api.sh https://clientes-mascotas-service-production.up.railway.app https://citas-service-production-c4b9c25c.up.railway.app
```

## Entregables (carpeta `docs/`)

- `diagrama-fisico.png`: diagrama físico del sistema (fuente: `diagrama-fisico.html`)
- `D_Mascota_Presentacion.pptx`: presentación de 20 diapositivas con el resumen de costos
- `Guion_Exposicion_D_Mascota.pdf` y `GUION_EXPOSICION.md`: guion para 6 expositores
- `DESPLIEGUE_CLOUD.md`: guía de despliegue en Railway
- `Problemas_Despliegue_Cloud.pdf` y `PROBLEMAS_DESPLIEGUE_CLOUD.md`: problemas del despliegue, soluciones y riesgos
