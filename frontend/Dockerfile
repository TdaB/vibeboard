FROM node:22-alpine AS build
WORKDIR /app
COPY package.json package-lock.json* ./
RUN npm install
COPY . .
ARG VITE_INGEST_GRAPHQL_URL=http://localhost:8080/graphql
ARG VITE_READ_GRAPHQL_URL=http://localhost:8082/graphql
ENV VITE_INGEST_GRAPHQL_URL=$VITE_INGEST_GRAPHQL_URL
ENV VITE_READ_GRAPHQL_URL=$VITE_READ_GRAPHQL_URL
RUN npm run build

FROM nginx:1.27-alpine
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
