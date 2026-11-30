# CAMP - ERD 및 REST API 설계 자료

## 1. ERD (Entity Relationship Diagram)

### 1.1 Entity 관계도

```mermaid
erDiagram
    MEMBER ||--o{ ATTENDANCE : has
    ACTIVITY ||--o{ ATTENDANCE : records
    ACTIVITY ||--o{ ATTACHMENT : contains

    MEMBER {
        BIGINT id PK
        VARCHAR student_number UK
        VARCHAR name
        VARCHAR department
        VARCHAR email
        VARCHAR phone_number
    }

    ACTIVITY {
        BIGINT id PK
        VARCHAR title
        TEXT description
        DATE activity_date
        VARCHAR location
        TEXT report_content
    }

    ATTENDANCE {
        BIGINT id PK
        BIGINT member_id FK
        BIGINT activity_id FK
        VARCHAR status
    }

    ATTACHMENT {
        BIGINT id PK
        BIGINT activity_id FK
        VARCHAR original_filename
        VARCHAR stored_filename UK
        VARCHAR content_type
        VARCHAR file_path
        BIGINT file_size
    }
```

### 1.2 Entity 간 관계 및 제약조건

| 관계 | JPA 관계 | 설명 |
|---|---|---|
| Member - Attendance | Attendance의 `@ManyToOne` | 한 회원은 여러 출석 기록을 가질 수 있다. |
| Activity - Attendance | Attendance의 `@ManyToOne` | 한 활동에 여러 회원의 출석이 있을 수 있다. |
| Activity - Attachment | Activity의 `@OneToMany`, Attachment의 `@ManyToOne` | 하나의 활동에 여러 첨부파일을 넣을 수 있다. |

주요 DB 제약조건:

- `Member.student_number`: 중복 학번 방지를 위한 UNIQUE
- `Attendance(member_id, activity_id)`: 복합 UNIQUE를 적용하여 동일 회원의 동일 활동 중복 출석 방지
- `Attachment.stored_filename`: 저장 파일명을 고유하게 관리하기 위한 UNIQUE

---

## 2. REST API 설계

### 2.1 공통 규칙

- 기본 API 경로: `/api`
- 데이터 교환 형식: JSON
- 파일 업로드: `multipart/form-data`
- 파일 다운로드: 파일 Resource 응답
- 단일 리소스 식별자: `{id}` 또는 `{activityId}`

### 2.2 회원, 활동, 출석 관리 API

| 기능 | Method | Endpoint | Request DTO | 성공 응답 |
|---|---|---|---|---|
| 회원 등록 | POST | `/api/members` | `MemberRequest` | 201 Created|
| 회원 조회 | GET | `/api/members` | - | 200 OK|
| 회원 상세 조회 | GET | `/api/members/{id}` | - | 200 OK|
| 회원 수정 | PUT | `/api/members/{id}` | `MemberRequest` | 200 OK|
| 회원 삭제 | DELETE | `/api/members/{id}` | - | 204 No Content |
| 회원 이름 검색 | GET | `/api/members/search?name={name}` | Query Parameter | 200 OK|
- 활동 관리도 같은 방식으로 운영된다.
- 출석 관리 중 특정 활동 출석조회나 출석 기록 등록에는 endpoint 사이에 activities/활동id를 추가한다.

회원 등록 요청 예시:

```json
{
  "studentNumber": "22600001",
  "name": "홍길동",
  "department": "AI Computer Science",
  "email": "gildong@handong.ac.kr"
}
```

활동 등록 요청 예시:

```json
{
  "title": "정기 모임",
  "description": "동아리 정기 모임",
  "activityDate": "2026-11-30",
  "location": "한동대학교 동방",
  "reportContent": "활동 내용을 작성합니다."
}
```

출석 등록 요청 예시:

```json
{
  "memberId": 1,
  "status": "ATTEND"
}
```


### 2.3 첨부파일 관리 API

| 기능 | Method | Endpoint | 요청 형식 | 성공 응답(예상) |
|---|---|---|---|---|
| 활동 파일 업로드 | POST | `/api/activities/{activityId}/attachments` | `multipart/form-data` (`files`) | 201 Created |
| 파일 정보 조회 | GET | `/api/attachments/{id}` | - | 200 OK |
| 파일 다운로드 | GET | `/api/attachments/{id}/download` | - | 200 OK |
| 파일 삭제 | DELETE | `/api/attachments/{id}` | - | 204 No Content |


### 2.4 인증 API 및 보안 설계

| 기능 | 경로(예시) | 설명 |
|---|---|---|
| Google 로그인 시작 | `/oauth2/authorization/google` | Google 인증 페이지로 이동 |
| OAuth2 로그인 콜백 | `/login/oauth2/code/google` | Google 인증 결과 처리 |
| 로그아웃 | `/logout` | 인증 세션 종료 |

인증 및 인가 기준:

- 이메일 도메인이 `@handong.ac.kr`인지 검증한다.
- 인증되지 않은 사용자는 관리자 기능에 접근할 수 없도록 설정한다.

---

## 3. Request / Response DTO 설계

DTO는 Entity를 API에 직접 노출하지 않고, 클라이언트 요청 및 응답에 필요한 데이터만 전달하기 위해 사용한다.

| DTO | 구분 | 주요 데이터 및 역할 |
|---|---|---|
| `MemberRequest` | Request | 학번, 이름, 학과, 이메일, 전화번호 |
| `MemberResponse` | Response | 회원 ID 및 회원 정보 |
| `ActivityRequest` | Request | 제목, 설명, 활동 날짜, 장소, 보고서 본문 |
| `ActivityResponse` | Response | 활동 ID 및 활동 정보 |
| `AttendanceCreateRequest` | Request | 회원 ID, 출석 상태 |
| `AttendanceUpdateRequest` | Request | 변경할 출석 상태 |
| `AttendanceResponse` | Response | 출석 ID, 회원 ID, 회원 이름, 활동 ID, 출석 상태 |
| `AttachmentResponse` | Response | 첨부파일 ID, 원본 파일명, 파일 크기 |
| `ApiError` | Error | 오류 코드 및 메시지 |
| `DownloadFile` | 내부 전달 객체 | 파일 원본명과 Resource를 Service에서 Controller로 전달 |


## 4. API 명세
|Method|	Endpoint	|Request|	Response|	HTTP Status|
|---|---|---|---|---|
|POST|	/api/members|	MemberRequest|	MemberResponse	|201 / 400, 409|
|GET|	/api/members?name&department&page&size&sort|	Query	|Page<MemberResponse>	|200 / 400|
|GET|	/api/members/{id}|	Path	|MemberResponse|	200 / 404|
|PUT|	/api/members/{id}|	MemberRequest	|MemberResponse	|200 / 400, 404, 409|
|DELETE|	/api/members/{id}|	Path	|없음|	204 / 404, 409|
|POST, GET|	/api/activities|	ActivityRequest, Query|	ActivityResponse, Page|	201, 200 / 400|
|GET, PUT, DELETE|	/api/activities/{id}|	Path, ActivityRequest|	ActivityResponse	|200, 204 / 400, 404|
|POST, GET|	/api/activities/{id}/attendances|	AttendanceCreateRequest	|AttendanceResponse	|201, 200 / 400, 404, 409|
|PUT, DELETE|	/api/attendances/{id}|	AttendanceUpdateRequest|	AttendanceResponse|	200, 204 / 400, 404|
|POST, GET|	/api/activities/{id}/attachments|	multipart files	|List<AttachmentResponse>|	201, 200 / 400, 404|
|GET|	/api/attachments/{id}/download	|Path|	파일 (Resource)|	200 / 404|

## 5. 테스트 결과
|테스트	|예상 결과|	실제 결과|
|---|---|---|
|이메일 형식이 틀린 회원 등록|	400 VALIDATION_ERROR	|400, 일치|
|빈 본문으로 회원 등록|	400 VALIDATION_ERROR	|400, 일치|
|정상 회원 등록	|201, MemberResponse	|500, 불일치|
|회원 목록 조회 (Try it out)	|200, Page	|500, 불일치|
|이름·학과 검색과 페이징|	200, 조건에 맞는 목록	|500, 불일치|
|존재하지 않는 회원 조회|	404 MEMBER_NOT_FOUND	|500, 불일치|
|회원 수정·삭제|	200, 204|	등록 실패로 미실행|


## 6. 예외 처리 계획

공통 예외 처리는 `@RestControllerAdvice`와 `@ExceptionHandler`를 이용하여 구현한다. 오류 응답은 `ApiError` DTO를 사용하여 코드와 메시지를 일관된 형식으로 제공한다.

예시 오류 응답:

```json
{
  "code": "MEMBER_NOT_FOUND",
  "message": "해당 회원을 찾을 수 없습니다."
}
```
