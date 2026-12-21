# 개발 노트 (2026-12-21)

## 0단계 - 현재 상태 확인

**이미 된 것**: 프로젝트 뼈대, Dockerfile(멀티 스테이지), docker-compose.yml(로컬 PostgreSQL),
CI workflow(PR → real PostgreSQL → build & test), `GET /health`, Flyway V1(btree_gist), application.yml 프로필 분리, AWS EC2 + SSH

**안 된 것**: 도메인 로직 전체, CD, 화면

## 1단계 - 관리사 CRUD + 공통 예외 처리

**한 일**: Caregiver 엔티티, CaregiverRepository, CaregiverService, CaregiverController, DTO(record),
GlobalExceptionHandler(@RestControllerAdvice), V2 마이그레이션

**결정과 이유**:
- 엔티티에 `activate()` / `deactivate()` 메서드를 두고 `@Setter` 미사용 → 상태 변경 경로를 명시해 실수 방지
- DTO를 `record`로 → 불변성 보장, 보일러플레이트 없음
- 예외 처리를 `@RestControllerAdvice` 한 곳에 집중 → 모든 컨트롤러에서 일관된 에러 형식

## 2단계 - 산모

**한 일**: Mother 엔티티, Repository, Service, Controller, V3 마이그레이션

## 3단계 - 배정 + 핵심 비즈니스 로직

**한 일**: Assignment 엔티티, V4 마이그레이션(CHECK + 배제 제약), AssignmentService, AssignmentController, 동시성 테스트

**결정과 이유**:
- 최소 5일 검증을 엔티티 생성자에 위치 → 엔티티가 항상 유효한 상태를 보장(불변식)
- 기간 중복 방지를 애플리케이션 선검사 + DB 배제 제약 이중으로 구성
  - 애플리케이션: 친절한 한국어 에러 메시지 제공
  - DB 배제 제약: 동시 요청으로 애플리케이션 검사를 빠져나가더라도 최종 차단
- `saveAndFlush()` 사용: 트랜잭션 커밋 전에 DB 제약 위반을 즉시 감지하기 위해

**겪은 오류와 해결**:
- Spring Boot 4.1.1에서 Flyway autoconfiguration이 자동 실행되지 않는 현상 발생
  - 원인: Spring Boot 4.x에서 Flyway 빈 초기화 순서 변경으로 추정 (추가 조사 필요)
  - 해결: SQL을 psql로 직접 적용 후 `baseline-on-migrate: true`로 우회, 추후 조사 예정

## 4단계 - 일정 보드 API

**한 일**: `GET /schedule-board?startDate=&endDate=` — 단일 JPQL 쿼리로 N+1 없이 조회

**결정과 이유**:
- `JOIN FETCH caregiver, mother` → 연관 엔티티를 한 번의 쿼리에 같이 가져와 N+1 방지
- 관리사별로 따로 조회하면 관리사 수 × 쿼리 수, JOIN FETCH면 쿼리 1번

## 5단계 - 화면

**한 일**: `static/index.html` — 일정 보드 테이블 + 배정 등록 폼 (새 의존성 없음)

---

## API 요청·응답 예시 (evidence/ 폴더에 추가)

### 관리사 등록 (정상)
```
POST /caregivers
{
  "name": "김관리",
  "phone": "010-1111-2222",
  "address": "서울시 강남구",
  "hireDate": "2024-01-15"
}
→ 201 Created
{
  "id": 1,
  "name": "김관리",
  "phone": "010-1111-2222",
  "address": "서울시 강남구",
  "status": "ACTIVE",
  "hireDate": "2024-01-15"
}
```

### 배정 등록 - 5일 미만 거부 (400)
```
POST /assignments
{ "caregiverId": 1, "motherId": 1, "startDate": "2025-03-01", "endDate": "2025-03-03", ... }
→ 400 Bad Request
{ "message": "배정 기간은 최소 5일이어야 합니다. 요청 기간: 3일" }
```

### 배정 등록 - 기간 중복 거부 (409)
```
POST /assignments  (이미 배정된 관리사에게 같은 기간 재요청)
→ 409 Conflict
{ "message": "해당 관리사는 요청 기간에 이미 배정이 있습니다." }
```
