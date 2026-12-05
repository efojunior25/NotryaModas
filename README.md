# Notrya Modas — Catálogo de E-commerce de Moda Full-Stack

MVP full-stack de catálogo e painel administrativo para loja de moda (**Notrya Modas**), desenvolvido em **Java 21 + Spring Boot 3** no backend e **React 19 + TypeScript + Vite + Tailwind CSS** no frontend.

## Funcionalidades

- **Catálogo público:** listagem de produtos, busca parcial case-insensitive e filtro por categoria.
- **Gestão administrativa (JWT):** autenticação via `POST /api/auth/login` com rotas de escrita protegidas por perfil `ADMIN` (Spring Security + JJWT).
- **Categorias e Produtos:** CRUD completo com variações (tamanho/cor) e upload/ordenação de mídia (`multipart/form-data`).
- **Migrations versionadas:** evolução do schema relacional (MySQL) gerenciada via **Flyway**.

## Stack Tecnológica

- **Backend:** Java 21, Spring Boot 3.2.5 (Web, Data JPA, Security, Validation), MySQL 8, Flyway, JJWT, Lombok, Maven.
- **Frontend:** React 19, TypeScript, Vite 8, Tailwind CSS 4, React Router 7, React Hook Form, Axios, React Hot Toast.
- **Infra / CI:** Docker Compose e GitHub Actions (`.github/workflows`).

## Principais Endpoints

| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Autenticação administrativa (retorna JWT) |
| `GET` | `/api/categories` | Lista categorias públicas |
| `GET/POST/PUT/DELETE` | `/api/categories/**` | Gestão de categorias (`/admin` protegido) |
| `GET/POST/PUT/DELETE` | `/api/products/**` | Gestão do catálogo de produtos |
| `POST/DELETE` | `/api/products/{id}/variants` | Cadastro e remoção de variações |
| `POST/DELETE` | `/api/products/{id}/media` | Upload e remoção de imagens do produto |

## Como Executar

1. Suba o banco de dados com Docker Compose:
   ```bash
   docker compose up -d
   ```
2. Execute o backend (`backend/`):
   ```bash
   cd backend
   ./mvnw spring-boot:run
   ```
3. Execute o frontend (`frontend/`):
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

## Autor

**Edson Oliveira** — [LinkedIn](https://www.linkedin.com/in/efojunior25/) · [GitHub](https://github.com/efojunior25)
