# Subir D Mascota a la nube (Railway) — ruta rápida

## Ya desplegado (proyecto `d-mascota` en Railway)

| Pieza | URL |
|---|---|
| Página (frontend) | https://frontend-production-3f5b7e1d.up.railway.app |
| clientes-mascotas-service | https://clientes-mascotas-service-production.up.railway.app |
| citas-service | https://citas-service-production-c4b9c25c.up.railway.app |

Se desplegó con la CLI desde la laptop (`railway up <carpeta> --path-as-root --service <servicio>`).
Para volver a subir un servicio después de un cambio:

```powershell
railway up clientes-mascotas-service --path-as-root --service clientes-mascotas-service
```

Lo de abajo es la guía para hacerlo desde la web, por si hay que repetirlo desde cero.

Tiempo estimado: 30–45 minutos la primera vez. **Hazlo al menos un día antes de la exposición**, no el mismo día.

Usamos **Railway** porque despliega directo desde GitHub usando los `Dockerfile` que ya tiene cada servicio y ofrece MySQL con un clic. El frontend puede ir también en Railway (tiene su propio `Dockerfile` con nginx) o en **Netlify Drop**.

Qué vas a tener al final:

| Pieza | Dónde | URL de ejemplo |
|---|---|---|
| MySQL | Railway | (interna) |
| clientes-mascotas-service | Railway | `https://clientes-xxxx.up.railway.app` |
| citas-service | Railway | `https://citas-xxxx.up.railway.app` |
| Frontend (`index.html`) | Railway (o Netlify) | `https://frontend-xxxx.up.railway.app` |

---

## 0. Antes de empezar

1. Sube los cambios a GitHub (rama `main` del repo `d-mascota-microservices`):
   ```powershell
   git add -A
   git commit -m "Correcciones y preparación para la nube"
   git push
   ```
2. Crea cuenta en https://railway.com con **Login with GitHub**. El plan de prueba da crédito gratis suficiente para la exposición.
3. Crea cuenta en https://app.netlify.com (también con GitHub).

> Si el repo es de un compañero, él tiene que dar acceso a Railway a ese repo, o tú haces un *fork* y despliegas desde tu fork.

## 1. Base de datos MySQL

1. En Railway: **New Project → Deploy MySQL** (o en un proyecto vacío: **+ Create → Database → MySQL**).
2. Espera a que quede en verde. No hace falta crear tablas: los servicios crean las bases (`createDatabaseIfNotExist=true`) y las tablas (`ddl-auto: update`) solos.

## 2. clientes-mascotas-service

1. En el mismo proyecto: **+ Create → GitHub Repo →** elige `d-mascota-microservices`.
2. Abre el servicio creado → **Settings**:
   - **Source → Root Directory:** `/clientes-mascotas-service`  (Railway detecta el `Dockerfile` solo).
   - Cambia el nombre del servicio a `clientes-mascotas-service`.
3. Pestaña **Variables → Raw Editor**, pega esto tal cual:
   ```
   SPRING_DATASOURCE_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/db_clientes_mascotas?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima
   SPRING_DATASOURCE_USERNAME=${{MySQL.MYSQLUSER}}
   SPRING_DATASOURCE_PASSWORD=${{MySQL.MYSQLPASSWORD}}
   JAVA_TOOL_OPTIONS=-XX:MaxRAMPercentage=75
   ```
   (`MySQL` es el nombre del servicio de base de datos; si lo renombraste, cambia esa palabra.)
4. **Settings → Networking → Generate Domain.** Si pregunta el puerto, pon `8080` (el servicio usa la variable `PORT` que Railway le da).
5. Espera el deploy (3–5 min la primera vez). Prueba en el navegador:
   `https://TU-DOMINIO-CLIENTES/actuator/health` → debe decir `{"status":"UP"}`.

## 3. citas-service

1. **+ Create → GitHub Repo →** el mismo repo otra vez.
2. **Settings → Root Directory:** `/citas-service`. Nombre: `citas-service`.
3. **Variables → Raw Editor:**
   ```
   SPRING_DATASOURCE_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/db_citas?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima
   SPRING_DATASOURCE_USERNAME=${{MySQL.MYSQLUSER}}
   SPRING_DATASOURCE_PASSWORD=${{MySQL.MYSQLPASSWORD}}
   CLIENTES_SERVICE_URL=https://TU-DOMINIO-CLIENTES
   JAVA_TOOL_OPTIONS=-XX:MaxRAMPercentage=75
   ```
   En `CLIENTES_SERVICE_URL` pon la URL del paso 2.4, **sin** `/` al final.
4. **Networking → Generate Domain** (puerto `8080`).
5. Prueba: `https://TU-DOMINIO-CITAS/actuator/health` → `{"status":"UP"}`.

## 4. Frontend

Primero, abre `frontend/config.js` y pon las dos URLs reales (sin `/` al final):
```js
window.DMASCOTA_CONFIG = {
  clientesUrl: "https://TU-DOMINIO-CLIENTES",
  citasUrl: "https://TU-DOMINIO-CITAS",
};
```

### Opción A (recomendada): también en Railway
1. Commit y push de `config.js`:
   ```powershell
   git add frontend/config.js
   git commit -m "URLs de la nube para el frontend"
   git push
   ```
2. En Railway: **+ Create → GitHub Repo →** el mismo repo.
3. **Settings → Root Directory:** `/frontend` (usa el `Dockerfile` con nginx que está ahí). Nombre: `frontend`.
4. **Networking → Generate Domain** (puerto `8080`). Esa es la URL que muestras en la exposición.

### Opción B: Netlify Drop
1. Entra a https://app.netlify.com/drop y **arrastra la carpeta `frontend`** completa.
2. Netlify te da una URL. En **Site configuration → Change site name** ponle algo como `d-mascota`.
3. Haz commit y push de `config.js` para que quede guardado.

## 5. Comprobar que todo funciona en la nube

Desde Git Bash, en la carpeta del proyecto:

```bash
bash pruebas-api.sh https://TU-DOMINIO-CLIENTES https://TU-DOMINIO-CITAS
```

Debe terminar en `Resultado: 29 correctas, 0 fallidas`. Luego abre la URL del frontend, entra con **admin / 1234** y registra un cliente, una mascota y una cita.

## 6. Problemas comunes

| Síntoma | Causa / solución |
|---|---|
| Deploy falla con `Communications link failure` | Las variables `SPRING_DATASOURCE_*` están mal escritas o el servicio MySQL tiene otro nombre. Revisa el paso 2.3. |
| `/actuator/health` no responde | Mira **Deployments → View logs**. Si dice *OutOfMemory*, confirma que pusiste `JAVA_TOOL_OPTIONS`. |
| El frontend dice "No se pudo cargar clientes: Failed to fetch" | `config.js` tiene una URL mala, o usaste `http://` en vez de `https://`. |
| Crear cita responde "No se pudo validar la mascota…" | `CLIENTES_SERVICE_URL` en citas-service está mal o tiene `/` al final. |
| La primera petición tarda | Normal tras un deploy; recarga. |

## Plan B para el día de la exposición

Si el internet o Railway fallan, el proyecto corre igual en local con `levantar.bat`. Ten MySQL encendido y prueba el plan B la noche anterior.
