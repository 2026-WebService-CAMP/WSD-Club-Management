# CAMP · 동아리 관리 API

CAMP(Club Activity Management Platform)는 한동대학교 동아리의 회원, 활동, 출석, 보고서와 첨부파일을 관리합니다. 한 계정으로 여러 동아리에 가입할 수 있고, 동아리마다 담당 역할이 다를 수 있습니다.

[서비스 화면](https://wsd-club-management-front.vercel.app/) · [프론트엔드 저장소](https://github.com/2026-WebService-CAMP/WSD-Club-Management-front) · [배포 서버 Swagger UI](https://wsd-club-management.onrender.com/swagger-ui.html)

## 시스템 구성

React가 같은 도메인의 API를 호출하면 Vite 또는 Vercel이 Spring Boot로 요청을 전달합니다. Spring Security가 Google 계정과 세션을 확인하고, 서비스가 선택한 동아리 범위에서 데이터를 처리합니다.

| 구성 | 사용 기술과 역할 |
| --- | --- |
| 서버 | Java 17, Spring Boot 4.2.0, Gradle Wrapper |
| 로그인 | Spring Security, Google OAuth2 및 OpenID Connect |
| 저장 | Spring Data JPA와 MariaDB에 업무 데이터와 파일 정보를 저장하고 실제 파일은 서버 디스크에 보관 |
| 명세 | springdoc OpenAPI와 Swagger UI |

## 로컬 실행

### 1. 개발용 DB 준비

기존 MariaDB를 사용하거나 Docker Compose로 별도 DB를 시작합니다. 아래 명령은 저장소 루트에서 실행합니다.

```bash
docker compose up -d mariadb
docker compose ps
```

Compose 기본 연결 주소는 `jdbc:mariadb://localhost:3307/week12`입니다. DB가 연결을 받을 준비가 되면 [compose.yaml](compose.yaml)의 사용자와 비밀번호를 서버 실행 환경에 지정합니다.

> **기존 DB 사용 시 주의**
> 서버가 시작할 때 [schema.sql](src/main/resources/schema.sql)을 실행한 후 JPA가 구조를 검증합니다. 기존 회원과 활동에는 동아리 ID 1이 지정되며, 학번 중복 검사는 동아리 단위로 바뀝니다. 기존 회원의 동아리 관리자 권한은 기본적으로 꺼져 있습니다. 운영 DB 적용 전에 백업하고 복제본에서 변경을 확인하세요.

### 2. 로그인과 환경변수 설정

Google OAuth 웹 클라이언트에 로컬 리디렉션 URI `http://localhost:5173/login/oauth2/code/google`을 등록합니다. IntelliJ 실행 구성 또는 서버를 실행하는 셸에 아래 값을 설정합니다. 비밀번호와 클라이언트 시크릿은 저장소에 올리지 않습니다.

| 환경변수 | 설정값 |
| --- | --- |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | 필수. MariaDB JDBC 주소, 사용자, 비밀번호 |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | 필수. Google OAuth 웹 클라이언트 정보 |
| `ADMIN_EMAILS` | 필수. 전체 관리자 학교 이메일을 쉼표로 구분 |
| `CAMP_CLUBS` | 기본값 `1=CAMP,2=포커스,3=어쿠스틱`. 이름을 변경할 때 기존 ID를 유지 |
| `FRONTEND_URL` | 로그인 성공 후 이동할 주소. 기본값 `http://localhost:5173` |
| `OAUTH_REDIRECT_BASE` | 로컬에서는 `http://localhost:5173` 권장. 생략하면 요청 주소에서 계산 |
| `PORT`, `UPLOAD_DIR` | 기본값은 각각 `8080`, `upload-files` |

### 3. 서버 실행 및 확인

```bash
./gradlew bootRun
```

[로컬 Swagger UI](http://localhost:8080/swagger-ui.html)와 [OpenAPI JSON](http://localhost:8080/v3/api-docs)에서 경로를 확인합니다. 실제 회원·활동 요청에는 인증 세션이 필요합니다. [프론트엔드 실행 안내](https://github.com/2026-WebService-CAMP/WSD-Club-Management-front#readme)에 따라 브라우저에서 로그인하세요.

## 발표용 데모와 운영 모드

`CAMP_DEMO_MODE=true`가 기본값입니다. Google에서 이메일 인증을 마친 사용자에게 God's fellows(-4)와 한방스윙스(-5)를 공통으로 보여 줍니다. 데모 데이터는 모든 로그인 사용자가 볼 수 있으므로 가상 명단과 공개 가능한 자료만 입력하세요. Google OAuth 클라이언트의 허용 대상도 확인해야 합니다.

운영 시에는 `CAMP_DEMO_MODE=false`로 설정하세요. 아래 학교 이메일과 소속 조건은 운영 모드에 해당합니다. 운영용 동아리는 양수 ID를 사용합니다.

## 역할과 동아리 선택

| 역할 | 접근 범위 | 가능한 작업 |
| --- | --- | --- |
| 전체 관리자 | 등록된 모든 동아리 | 동아리 관리자 지정·해제 및 동아리 운영 |
| 동아리 관리자 | 관리자로 지정된 동아리 | 일반 회원 관리, 활동 관리, 출석 기록, 보고서 작성, 파일 관리 |
| 동아리 회원 | 자신의 학교 이메일이 등록된 동아리 | 회원 이름·학부 조회, 활동·출석·보고서 열람, 파일 다운로드 |

처음에는 전체 관리자가 동아리를 선택하고 회원 메뉴에서 학생의 학교 이메일을 등록합니다. 관리자 지정도 같은 화면에서 진행합니다. 관리자 회원 정보를 수정하거나 삭제하려면 먼저 관리자 권한을 해제합니다.

## API 사용 순서

1. 검증된 `@handong.ac.kr` 계정으로 로그인하고 `GET /api/auth/me`의 `clubs`에서 동아리 ID와 역할을 확인합니다.
2. 회원·활동·출석·파일 요청에 선택한 ID를 `X-Club-Id` 헤더로 보냅니다. 목록에 없는 ID는 사용할 수 없습니다.
3. 변경 요청에는 세션 쿠키와 함께 `XSRF-TOKEN` 쿠키 값을 `X-XSRF-TOKEN` 헤더로 보냅니다.

| 기능 | 메서드와 경로 |
| --- | --- |
| 회원 검색·등록 | `GET /api/members?name=김&department=전산전자공학부&page=0&size=10`, `POST /api/members` |
| 회원 상세·수정·삭제 | `GET / PUT / DELETE /api/members/{id}` |
| 관리자 지정·해제 | `PATCH /api/members/{id}/role` |
| 활동 검색·등록 | `GET /api/activities?title=정기&sort=activityDate,desc`, `POST /api/activities` |
| 활동과 보고서 | `GET / PUT / DELETE /api/activities/{id}` |
| 출석 | `GET / POST /api/activities/{activityId}/attendances`, `PUT / DELETE /api/attendances/{id}` |
| 첨부파일 | `GET / POST /api/activities/{activityId}/attachments`, `GET /api/attachments/{id}/download`, `DELETE /api/attachments/{id}` |

관리자를 지정할 때 아래 JSON의 이메일을 해당 회원의 등록 이메일로 바꿉니다. 해제 시에는 `clubAdmin`을 `false`로 보냅니다.

```json
{
  "email": "student@handong.ac.kr",
  "clubAdmin": true
}
```

출석 상태는 출석·지각·결석·공결 중 하나입니다. 여러 파일은 multipart의 `files` 필드에 담습니다. 파일당 최대 10MB, 요청 전체 최대 30MB입니다.

## 테스트와 배포

```bash
./gradlew test --tests '*ClubServiceTest' --tests '*CampWorkflowTest'
./gradlew bootJar
```

위 단위 테스트는 모의 요청과 저장소로 권한을 검사합니다. 배포 전 실제 DB와 학교 계정으로 동아리 전환, 다른 동아리 접근 거부, 관리자 지정·해제, 파일 다운로드를 별도로 확인합니다.

Render에서는 [Dockerfile](Dockerfile)을 사용합니다. `FRONTEND_URL`과 `OAUTH_REDIRECT_BASE`를 Vercel 주소로 맞추고 Google에도 해당 주소의 `/login/oauth2/code/google`을 등록합니다. 재배포 후에도 첨부파일이 필요하면 `UPLOAD_DIR`을 영구 저장 경로로 설정합니다.
