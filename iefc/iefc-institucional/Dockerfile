# ---- Stage 1: instala dependências ----
FROM node:22-alpine AS deps

WORKDIR /app

COPY package.json package-lock.json* yarn.lock* pnpm-lock.yaml* ./
RUN \
    if [ -f yarn.lock ]; then yarn install --frozen-lockfile; \
    elif [ -f pnpm-lock.yaml ]; then npm i -g pnpm && pnpm i --frozen-lockfile; \
    else npm install; \
    fi

FROM deps AS dev

WORKDIR /app

COPY . .

EXPOSE 5173

CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0"]

FROM deps AS builder

WORKDIR /app
COPY . .
RUN npm run build

# ---- Stage 4: prod (nginx) ----
FROM nginx:stable-alpine AS prod

COPY --from=builder /app/dist /usr/share/nginx/html

# Substitui __FRONTEND_INSTANCE__ no index.html pelo valor de FRONTEND_INSTANCE ao iniciar
COPY docker-entrypoint.d/40-frontend-instance.sh /docker-entrypoint.d/40-frontend-instance.sh
RUN chmod +x /docker-entrypoint.d/40-frontend-instance.sh

# Configuração para SPA (React Router); index.html sem cache para refletir a instância roteada
RUN echo 'server { \
    listen 80; \
    root /usr/share/nginx/html; \
    index index.html; \
    location = /index.html { add_header Cache-Control "no-store"; } \
    location / { try_files $uri $uri/ /index.html; } \
    }' > /etc/nginx/conf.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]