# 🎬 BotFlix — Recomendador de Filmes com Spring AI

Aplicação Web desenvolvida em **Java 21** e **Spring Boot 3** utilizando **Spring AI (Google GenAI)** para recomendar filmes personalizados com base no estado de espírito informado pelo usuário, integrando dados do **TMDB** e persistência em **PostgreSQL**.

## 🚀 Tecnologias Utilizadas
- **Backend:** Java 21, Spring Boot 3, Spring Web, Spring Data JPA
- **Inteligência Artificial:** Spring AI (`spring-ai-starter-model-google-genai`)
- **Banco de Dados:** PostgreSQL (via Docker Compose)
- **APIs Externas:** Google Gemini API & The Movie Database (TMDB)
- **Frontend:** HTML5, CSS3 e JavaScript puro (servido via `src/main/resources/static`)

## ⚙️ Como Executar o Projeto

### 1. Pré-requisitos
- Java 21+
- Docker e Docker Compose (para o banco PostgreSQL)
- Chave de API do **Google AI Studio** (`GEMINI_API_KEY`)
- Token de leitura da API do **TMDB** (`TMDB_TOKEN`)

### 2. Subir o banco de dados PostgreSQL
Na raiz do projeto, execute:
```bash
docker compose up -d