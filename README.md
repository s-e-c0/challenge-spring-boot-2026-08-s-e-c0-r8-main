# Spring 미션용 실습 저장소

챌린지가 제공하는 이 작은 API를 매주 개선합니다. 이 저장소는 교재나 강의가 아니라 미션을 실행하고 증거를 남기는 작업 환경입니다. 홈페이지에서 미션을 시작하면 생성되는 `submit/<mission-slug>` 브랜치에서 작업하세요.

주차별 요구사항과 근거형 질문은 [`missions/README.md`](missions/README.md)에 있습니다. 구현, 테스트, 설명과 질문 답변을 매주 하나의 PR에 함께 제출합니다.

## 시작 환경

- Java 17
- Maven 3.9 이상
- Spring Boot Web·Validation·AOP·JDBC
- 테스트용 H2 데이터베이스

기본 코드는 `/health` 엔드포인트와 매주 확장할 `challenge_user`·`todo` H2 테이블만 제공합니다. `ChallengeApplicationTest`는 전체 애플리케이션 컨텍스트, HTTP 요청, JDBC 연결과 테스트 전용 AOP 프록시가 동작하는지만 확인합니다. Todo API, 리포지토리, 서비스나 미션의 정답은 미리 제공하지 않습니다.

```bash
mvn spring-boot:run
mvn --batch-mode --no-transfer-progress test
```

제출할 때는 `evidence/<mission-slug>.md`에 변경, 검증, 선택 근거와 질문 답변을 남긴 뒤 홈페이지의 **제출 PR 만들기**를 누릅니다.
