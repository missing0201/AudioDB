# Builds the React app and serves it with Caddy. "frontend" is the FRONTEND_DIR folder.
FROM node:22-alpine AS build
WORKDIR /app
COPY --from=frontend package.json package-lock.json ./
RUN npm ci
COPY --from=frontend index.html vite.config.js ./
COPY --from=frontend public ./public
COPY --from=frontend src ./src
ARG VITE_AUTH0_DOMAIN
ARG VITE_AUTH0_CLIENT_ID
ARG VITE_AUTH0_AUDIENCE
RUN npm run build

FROM caddy:2-alpine
COPY Caddyfile /etc/caddy/Caddyfile
COPY --from=build /app/dist /srv
