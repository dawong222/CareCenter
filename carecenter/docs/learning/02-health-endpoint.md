# 헬스체크 엔드포인트

## 한 일

- `global/HealthController.java` 생성
- `GET /health` → `200 OK`, body: `"UP"`

## 결정과 이유

**Spring Boot Actuator 대신 커스텀 컨트롤러를 선택한 이유**
- Actuator는 `/actuator/health` 외에도 `/actuator/env`, `/actuator/beans` 등 민감한 엔드포인트를 기본으로 활성화한다. 로그인 기능(6단계) 전에 배포 서버를 외부에 열어두면 보안 위험이 있다
- 지금 목적은 "앱이 떴는가" 하나뿐이라 커스텀 컨트롤러로 충분하다
- 필요하면 나중에 Actuator를 추가하고 노출 범위를 명시적으로 제한하면 된다

**`global` 패키지에 둔 이유**
- 헬스체크는 특정 도메인(caregiver, mother 등)에 속하지 않는다
- 프로젝트 규칙상 예외 처리·공통 응답·설정은 `global` 패키지에 모은다

**응답을 단순 문자열 `"UP"`으로 한 이유**
- 헬스체크의 목적은 HTTP 200이 돌아오는지 확인하는 것이다
- 프로젝트 규칙에서 record DTO는 도메인 API 응답에 적용되는 규칙이며, 운영용 유틸리티 엔드포인트에 굳이 적용할 필요는 없다

## 겪은 오류와 해결

특이사항 없음.

## 면접 예상 질문

**Q. Spring Boot Actuator를 사용하지 않은 이유는 무엇인가요?**
로그인 기능 도입 전 단계라 Actuator가 기본으로 노출하는 `/actuator/env`, `/actuator/beans` 같은 엔드포인트가 보안 위협이 될 수 있습니다. 현재 목적은 첫 배포 확인뿐이라 커스텀 컨트롤러로 충분하고, 나중에 Actuator가 필요해지면 `management.endpoints.web.exposure.include`로 노출 범위를 명시적으로 제한해 추가할 계획입니다.

**Q. 헬스체크 엔드포인트에 DB 연결 확인은 넣지 않았나요?**
현재는 "앱 프로세스가 살아있는가"만 확인합니다. DB 연결 상태까지 포함한 헬스체크는 로드 밸런서나 쿠버네티스의 liveness/readiness probe에서 활용하는 패턴인데, 지금은 EC2 단일 서버 환경이라 그 수준까지 필요하지 않습니다. 필요해지면 Actuator의 `/actuator/health`가 DataSource 체크를 자동으로 포함하므로 그때 전환할 수 있습니다.
