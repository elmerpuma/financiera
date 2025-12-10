FROM node:18-alpine AS build
WORKDIR /app
COPY package.json package-lock.json* ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:alpine
# Copy SPA build output (Angular v17 places files under dist/<app>/browser)
COPY --from=build /app/dist/financiera-frontend/browser /usr/share/nginx/html
# SPA routing fallback
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
