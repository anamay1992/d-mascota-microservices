# Sirve index.html, app.js, styles.css y config.js con nginx.
# Railway (u otra plataforma) define PORT; en local usa 80.
FROM nginx:1.27-alpine
ENV PORT=80
COPY nginx.conf.template /etc/nginx/templates/default.conf.template
COPY index.html app.js styles.css config.js /usr/share/nginx/html/
