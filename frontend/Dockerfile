FROM node:22-alpine
WORKDIR /app

COPY package*.json ./
RUN npm install

COPY . .
EXPOSE 5173

# Vite dev server for local/demo use. For production, build and serve static assets.
CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0", "--port", "5173"]
