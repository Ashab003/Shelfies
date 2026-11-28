# ---------- Stage 1: build the React app ----------
FROM node:20-alpine AS build

WORKDIR /app

# Copy package files and install dependencies (cached while package-lock.json doesn't change)
COPY package.json package-lock.json ./
RUN npm ci

# Copy source code
COPY . .

# Vite puts this URL into the built JS. "/api" = same server as the page;
# nginx (below) forwards /api to the Spring Boot container
ARG VITE_API_URL=/api
ENV VITE_API_URL=$VITE_API_URL

# Build for production
RUN npm run build

# ---------- Stage 2: serve the built files with nginx ----------
FROM nginx:alpine

# Copy built assets from build stage
COPY --from=build /app/dist /usr/share/nginx/html

# Copy custom nginx config
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
