// URLs de los microservicios.
// Si la página se abre en local (archivo, localhost o 127.0.0.1) usa los servicios locales;
// si se abre desde la nube usa los servicios desplegados en Railway.
(function () {
  const host = window.location.hostname;
  const esLocal = host === "" || host === "localhost" || host === "127.0.0.1";

  window.DMASCOTA_CONFIG = esLocal
    ? {
        clientesUrl: "http://localhost:8081",
        citasUrl: "http://localhost:8082",
      }
    : {
        clientesUrl: "https://clientes-mascotas-service-production.up.railway.app",
        citasUrl: "https://citas-service-production-c4b9c25c.up.railway.app",
      };
})();
