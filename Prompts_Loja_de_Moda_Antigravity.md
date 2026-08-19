# Catálogo de Loja de Moda — Prompts para o Antigravity IDE

**Como usar este documento:** cada seção abaixo é um **prompt pronto**, pensado pra ser colado, um de cada vez, na conversa com o agente do Antigravity, na ordem em que aparecem. Espere o agente terminar e revisar/compilar antes de mandar o próximo. O primeiro prompt (Prompt 0) é o "prompt-mestre" — cole ele sempre no início de uma nova sessão/thread pra dar contexto ao agente, mesmo que já tenha colado antes.

Escopo desta primeira fase (reduzido em relação ao PDF que você tinha, que era um projeto mais completo com e-commerce e dois perfis de usuário):

- ✅ Catálogo público de produtos (sem carrinho, sem checkout, sem pagamento)
- ✅ Login de administrador (só ADMIN por enquanto, sem LOJISTA — dá pra adicionar depois)
- ✅ CRUD de produtos, variações (tamanho/cor) e categorias pelo admin
- ✅ Upload de fotos dos produtos
- ✅ Busca por nome e filtro por categoria
- 🎨 Inspiração visual: [Moda Center](https://omodacenter.com.br/) — banners grandes de destaque, grid de categorias, cards de produto simples com imagem/nome/preço, navegação por categoria no topo

---

## Prompt 0 — Contexto do projeto (mestre-prompt, cole sempre no início)

```
Vamos construir um catálogo de loja de moda chamado "Loja Moda Edson" (ajuste o nome se quiser).

CONTEXTO:
- Backend: Java 21 + Spring Boot 3, arquitetura em camadas (controller/service/repository/entity/dto)
- Banco de dados: MySQL
- Frontend: React 18 + TypeScript + Vite + TailwindCSS
- Autenticação: JWT, apenas perfil ADMIN por enquanto
- Objetivo do MVP: catálogo público de produtos (sem carrinho/checkout) + painel administrativo
  simples para o admin cadastrar categorias, produtos e variações (tamanho/cor), com upload de fotos

REGRAS DE NEGÓCIO:
- Um "produto" é definido por nome + modelo (ex: "Camisa Polo" modelo "Slim")
- Cada produto tem variações de tamanho e cor, cada variação com sua própria quantidade em estoque
- Um produto pode ter várias fotos, uma marcada como principal (thumbnail do card)
- A busca por nome é parcial e case-insensitive
- É possível filtrar produtos por categoria
- Não há carrinho de compras nem checkout nesta fase — é uma vitrine/catálogo

REFERÊNCIA VISUAL:
- Inspire-se no site https://omodacenter.com.br/ para o estilo do catálogo: banner de destaque
  no topo, navegação por categorias, grid de cards de produto com imagem, nome e um "chamada"
  (ex: preço ou "confira"), seções organizadas por categoria na home

Antes de começar cada etapa, monte um plano curto do que vai fazer e me mostre. Não pule etapas
sem eu confirmar. Sempre que criar/alterar arquivos, rode o build para garantir que compila.
```

---

## Prompt 1 — Estrutura inicial do projeto (monorepo)

```
Crie a estrutura inicial do projeto como um monorepo com duas pastas na raiz: `backend/` e
`frontend/`.

BACKEND (`backend/`):
- Gere um projeto Spring Boot 3.2+ com Java 21 usando Spring Initializr (via Maven), com as
  dependências: Spring Web, Spring Data JPA, Spring Security, Validation, MySQL Driver,
  e adicione manualmente jjwt-api, jjwt-impl, jjwt-jackson (versão 0.12.3) no pom.xml
- Configure `application.yml` (não .properties) com profiles `dev` e `prod`, lendo usuário/senha
  do banco e o segredo do JWT de variáveis de ambiente (nunca hardcoded)
- Crie a estrutura de pacotes:
  com.lojamoda.edson (ajuste o nome do pacote se preferir)
  ├── config/       (SecurityConfig, CorsConfig)
  ├── controller/
  ├── dto/request/  dto/response/
  ├── entity/
  ├── repository/
  ├── service/
  ├── security/     (JwtTokenProvider, JwtAuthenticationFilter, UserDetailsImpl)
  └── exception/    (handler global de exceções, respostas de erro padronizadas em JSON)

FRONTEND (`frontend/`):
- Crie um projeto com Vite + React + TypeScript
- Instale e configure TailwindCSS
- Instale: react-router-dom, axios, react-hook-form, react-hot-toast
- Crie a estrutura de pastas:
  src/
  ├── components/common/  components/products/  components/admin/  components/auth/
  ├── pages/
  ├── hooks/
  ├── services/
  ├── types/
  ├── context/
  └── utils/

Ao final, mostre a árvore de diretórios criada e confirme que tanto `mvn spring-boot:run`
quanto `npm run dev` sobem sem erro.
```

---

## Prompt 2 — Modelagem do banco de dados (MySQL)

```
Crie os scripts SQL de criação do banco (schema.sql ou uma pasta db/migrations se formos usar
Flyway — recomende se vale a pena usar Flyway aqui e por quê) com as seguintes tabelas:

1. users        — id, username (único), email (único), password (hash), role (ADMIN por
                   enquanto, mas deixe o campo como ENUM pensando em LOJISTA no futuro),
                   active, created_at, updated_at
2. categories   — id, name, description, active, created_at
3. products     — id, name, model, description, category_id (FK), active, created_at,
                   updated_at. Constraint única em (name, model)
4. product_variants — id, product_id (FK), size, color, stock_quantity, active, created_at,
                   updated_at. Constraint única em (product_id, size, color)
5. product_media    — id, product_id (FK), media_type (IMAGE por enquanto), file_path,
                   file_name, is_primary, display_order, created_at

Depois de criar os scripts, gere um seed (dados de exemplo) com:
- 1 usuário admin (username: admin, senha: uma senha de exemplo que eu vou trocar depois)
- 4 categorias (ex: Feminino, Masculino, Infantil, Acessórios)
- 6 produtos de exemplo distribuídos nessas categorias, cada um com 2-3 variações

Explique como rodar os scripts localmente (MySQL via Docker, se possível me dê também um
docker-compose.yml só para o banco de dados).
```

---

## Prompt 3 — Entidades JPA e Repositories

```
Com base no schema SQL criado, gere as entidades JPA em `entity/`:
User, Category, Product, ProductVariant, ProductMedia — com os relacionamentos corretos
(@OneToMany / @ManyToOne), enums para role e media_type, e anotações de validação básica.

Depois, crie os repositories em `repository/` estendendo JpaRepository, incluindo métodos
customizados que vamos precisar:
- ProductRepository: busca por nome (parcial, case-insensitive) e por categoria, com paginação
- CategoryRepository: buscar apenas categorias ativas
- UserRepository: findByUsername

Rode o projeto e confirme que o Hibernate consegue mapear as entidades sem erro (pode usar
ddl-auto: validate contra o schema criado no Prompt 2, não deixe o Hibernate recriar o banco).
```

---

## Prompt 4 — Autenticação JWT (só admin por enquanto)

```
Implemente a autenticação JWT para o painel administrativo:

- UserDetailsImpl implementando UserDetails a partir da entidade User
- JwtTokenProvider: gerar e validar tokens (defina expiração configurável via application.yml)
- JwtAuthenticationFilter: interceptar requisições e validar o token
- SecurityConfig: 
  - rotas públicas (GET de produtos e categorias) liberadas sem autenticação
  - rotas de escrita (POST/PUT/DELETE de produtos, categorias, upload de mídia) protegidas,
    exigindo role ADMIN
  - CORS configurado para aceitar o frontend em desenvolvimento (localhost:5173) e me avise
    onde vou precisar trocar isso em produção
- AuthController com POST /api/auth/login recebendo username/senha e retornando o token JWT
- Faça o hash de senha com BCrypt

Depois, me explique num resumo curto como o fluxo de login vai funcionar do lado do frontend
(onde guardar o token, como enviar nas próximas requisições).
```

---

## Prompt 5 — API de categorias e produtos (CRUD)

```
Implemente os services e controllers de Categoria e Produto:

CategoryController:
- GET /api/categories (público, lista categorias ativas)
- POST /api/categories (ADMIN)
- PUT /api/categories/{id} (ADMIN)
- DELETE /api/categories/{id} (ADMIN, soft delete via campo active)

ProductController:
- GET /api/products (público, paginado, com filtros opcionais: ?categoryId= e ?search=)
- GET /api/products/{id} (público, detalhe completo com variações e mídias)
- POST /api/products (ADMIN) — cria o produto e opcionalmente já com variações
- PUT /api/products/{id} (ADMIN)
- DELETE /api/products/{id} (ADMIN, soft delete)
- POST /api/products/{id}/variants (ADMIN) — adicionar variação
- DELETE /api/products/{id}/variants/{variantId} (ADMIN)

Crie DTOs de request e response separados das entidades (nunca expor a entidade JPA direto na
API). Adicione validação (@Valid) nos DTOs de request com mensagens de erro em português.

Depois, gere uma collection do Postman (ou um arquivo .http) com exemplos de todas essas
chamadas, incluindo um exemplo de login seguido de uma chamada autenticada.
```

---

## Prompt 6 — Upload de imagens dos produtos

```
Implemente o upload de imagens dos produtos:

- FileUploadService: recebe um MultipartFile, valida tipo (apenas jpg/png/webp) e tamanho
  máximo (ex: 5MB), salva em uma pasta local configurável (ex: ./uploads/products/) com nome
  único gerado (UUID), e retorna o caminho salvo
- POST /api/products/{id}/media (ADMIN, multipart/form-data) — associa a imagem ao produto,
  permite marcar como is_primary
- DELETE /api/products/{id}/media/{mediaId} (ADMIN)
- Exponha as imagens salvas como recurso estático (ex: /uploads/**) para o frontend conseguir
  exibir via URL

Me avise se para produção (fora do meu ambiente local) faz mais sentido migrar isso para um
storage tipo S3/Cloudflare R2 no futuro, sem implementar agora — só deixe a nota.
```

---

## Prompt 7 — Design system do frontend (inspirado no Moda Center)

```
Antes de montar as páginas, configure o design system do frontend em Tailwind, com uma
identidade visual de loja de moda inspirada em referências como o site omodacenter.com.br:
banner de destaque grande no topo da home, navegação por categorias visível, cards de produto
limpos com foto em destaque.

- Defina uma paleta de cores no tailwind.config (cor primária, cor de destaque/CTA, tons
  neutros para texto e fundo) — sugira 2-3 paletas e eu escolho
- Defina a tipografia (fonte via Google Fonts, tamanhos para título/subtítulo/corpo)
- Crie componentes comuns reutilizáveis em components/common/: Header (com navegação por
  categoria e busca), Footer, Loading (spinner), Pagination, Button, Badge (para "novo" ou
  "sem estoque")
- Crie um layout base (Layout.tsx) que envolve as páginas com Header + Footer

Me mostre um preview visual (pode ser um componente simples renderizado) antes de seguir para
as páginas de catálogo.
```

---

## Prompt 8 — Catálogo público (Home, listagem, busca, detalhe do produto)

```
Implemente as páginas públicas do catálogo:

- services/productService.ts e services/categoryService.ts (chamadas com axios à API)
- hooks/useProducts.ts e hooks/useDebounce.ts (debounce de 300ms na busca por nome)
- Home.tsx: banner de destaque no topo, seções de categorias em destaque, grid dos produtos
  mais recentes
- ProductsPage.tsx: listagem completa com busca por nome (com debounce) e filtro por categoria
  via botões/chips, com paginação
- ProductCard.tsx: imagem principal, nome, modelo, categoria, indicação visual de "tem
  estoque" ou "esgotado" (calculado a partir das variações)
- ProductDetail.tsx: galeria de imagens, seletor de tamanho e cor (mostrando quais combinações
  têm estoque), descrição completa

Todas as páginas precisam funcionar sem estar logado (é um catálogo público). Trate os estados
de loading e vazio ("nenhum produto encontrado") de forma amigável.
```

---

## Prompt 9 — Login do administrador e proteção de rotas

```
Implemente a autenticação no frontend:

- context/AuthContext.tsx: guarda o usuário logado e o token (em memória + localStorage),
  expõe login(), logout() e o estado isAuthenticated
- services/authService.ts: chama POST /api/auth/login e trata erros de credenciais inválidas
- Interceptor do axios (services/api.ts) que injeta o token JWT no header Authorization de
  toda requisição, e redireciona para /login se receber 401
- Login.tsx: formulário de login (react-hook-form) com validação e mensagem de erro clara
- PrivateRoute.tsx: componente de rota protegida que redireciona para /login se não autenticado
- Adicione um link discreto de "Área administrativa" no rodapé, não no menu principal (o
  catálogo é público, o admin não precisa aparecer em destaque para visitantes)

Teste o fluxo completo: logout deve limpar o token e redirecionar; tentar acessar uma rota
admin sem login deve redirecionar para /login.
```

---

## Prompt 10 — Painel administrativo (CRUD de produtos e categorias)

```
Implemente o painel administrativo (rotas protegidas, dentro de /admin):

- AdminDashboard.tsx: visão geral simples (total de produtos, categorias, produtos sem
  estoque)
- Gestão de categorias: listar, criar, editar, desativar
- Gestão de produtos:
  - ProductList (admin): tabela com busca, editar, desativar
  - ProductForm: criar/editar produto (nome, modelo, categoria, descrição) + gestão de
    variações (adicionar/remover linhas de tamanho, cor, estoque) + upload de múltiplas
    imagens com preview antes de salvar e opção de marcar a principal
- Use react-hot-toast para feedback de sucesso/erro nas ações

Ao final, revise comigo a experiência completa: cadastrar uma categoria nova, cadastrar um
produto com 2 variações e 2 fotos, e conferir que ele aparece corretamente no catálogo público.
```

---

## Prompt 11 — Ajustes finais, testes e execução local

```
Faça uma revisão geral do projeto:

- Confira que não há credenciais nem segredos hardcoded (tudo via variável de ambiente)
- Adicione um arquivo .env.example (frontend) e um exemplo de variáveis de ambiente do backend
  (sem valores reais) documentando o que precisa ser configurado
- Escreva um README.md na raiz explicando: pré-requisitos, como subir o banco (docker-compose),
  como rodar backend e frontend localmente, e a lista de rotas da API
- Sugira (sem implementar ainda, só como próximo passo) quais testes automatizados valeriam
  mais a pena começar primeiro no backend (ex: ProductService, JwtTokenProvider)

Rode o projeto do zero seguindo o próprio README para confirmar que os passos batem com a
realidade.
```

---

## Ideias para depois do MVP (não peça ainda, é só referência futura)

- Perfil LOJISTA (múltiplos lojistas cadastrando seus próprios produtos, como no PDF original)
- Deploy em produção (Docker + servidor, ou Railway/Render pro backend e Vercel/Netlify pro
  frontend)
- Migração do storage de imagens para S3/R2
- Testes automatizados (JUnit 5 + Mockito no backend, Testing Library no frontend)
- Página institucional (sobre a loja, contato, WhatsApp), como no Moda Center
