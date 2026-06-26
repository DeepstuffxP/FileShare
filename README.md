# File Sharing API

A backend REST API for uploading and sharing files securely. Files are stored on AWS S3, metadata in PostgreSQL, and the whole thing is containerized with Docker and deployed on AWS EC2.

## What it does

- Upload any file and get a shareable download link
- Links expire after 7 days — a scheduled job runs at midnight and automatically deletes expired files from both S3 and the database
- Every download is tracked so you can see how many times your file was accessed
- Files are served via S3 presigned URLs — downloads go directly from S3 to the user, not through the server
- JWT authentication — only you can manage your own files

## Tech

- Java 21, Spring Boot 4.1.0
- Spring Security + JWT
- AWS S3 — file storage
- PostgreSQL — metadata storage
- Spring Data JPA + Hibernate
- Docker + Docker Compose
- Deployed on AWS EC2 (Mumbai)
- Swagger UI for API docs

## Run with Docker

```bash
git clone https://github.com/DeepstuffxP/FileShare.git
cd FileShare
cp .env.example .env
# fill in your values in .env
docker-compose up --build
```

App runs at `http://localhost:8080`


## API Endpoints

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Create account |
| POST | `/api/auth/login` | Login and get JWT token |

### Files (requires Authorization: Bearer token)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/files/upload?expiryDays=7` | Upload a file |
| GET | `/api/files/my` | List your files |
| GET | `/api/files/{id}/download` | Get presigned download URL |
| DELETE | `/api/files/{id}` | Delete your file |

Swagger UI available at `/swagger-ui/index.html`

## Live demo

`http://13.233.13.150:8080/index.html`

## Environment variables

Copy `.env.example` to `.env` and fill in:

```
DB_PASSWORD=
AWS_REGION=
AWS_S3_BUCKET=
AWS_ACCESS_KEY=
AWS_SECRET_KEY=
```
