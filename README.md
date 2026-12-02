# java-kotlin-springboot

**Java와 Spring Boot**로 커머스 주문·결제 API를 만드는 연습 프로젝트입니다.
Java를 주 언어로 쓰고, 핵심 주문 흐름은 **Kotlin**으로도 다시 만들어 두 언어를 비교합니다.
단순 CRUD보다 실무에서 중요한 트랜잭션, 동시성, 성능, 외부 연동, 장애 대응, 운영에 집중합니다.

## 목표
- 재고·주문·결제가 얽힌 기능을 데이터 정합성을 지키면서 구현할 수 있다.
- 동시 요청이나 느리고 실패하는 외부 서비스 같은 실무 상황을 테스트로 재현하고 해결할 수 있다.
- 같은 기능을 Kotlin으로 옮기면서 두 언어의 차이를 설명할 수 있다.
- Docker로 개발 환경, DB, 배포용 이미지를 다룰 수 있다.

## 피드백 환영합니다
이 저장소는 공부하면서 만드는 연습 프로젝트입니다.
코드를 보다가 이상한 점, 더 나은 방법, 실무에서는 다르게 한다는 의견 등 무엇이든 편한 방식으로 남겨 주세요.
과제는 직접 풀면서 배우는 것이 목적이라, 정답 코드보다는 방향을 짚어 주는 의견이 더 도움이 됩니다.

## 로드맵 요약
회차별 상세 계획은 [docs/ROADMAP.md](docs/ROADMAP.md)에 있습니다.

| 단계 | 회차 | 내용 | 상태 |
|---|---|---|---|
| 1. Java 기초 | 1~4 | Spring 없이 순수 Java로 주문 도메인 만들기 | 진행 중 |
| 2. Spring Boot 핵심 | 5~8 | 의존성 주입, REST API 설계, 테스트 전략, 운영 기초 | 예정 |
| 3. 데이터와 정합성 | 9~14 | JPA와 MySQL, 트랜잭션, 동시성, 성능, 동적 검색(QueryDSL), 캐시 | 예정 |
| 4. 외부 연동과 신뢰성 | 15~18 | 결제 연동, 실패 대응과 멱등성, 이벤트, 인증과 인가 | 예정 |
| 5. Kotlin | 19~24 | 핵심 주문 흐름을 Kotlin 앱으로 다시 만들며 비교 | 예정 |
| 6. 배포와 운영 | 25~28 | 배포용 이미지, CI, 부하 테스트, (선택) AWS 배포 | 예정 |

## 진행 방식
- 루틴(Claude Code 클라우드 예약 작업)이 회차별 과제를 `main`에 올립니다.
- 과제는 `task` 브랜치에서 풀고, 회차마다 PR을 엽니다. PR을 열거나 push하면 루틴이 테스트를 돌리고 PR에 리뷰를 남깁니다.
- 리뷰를 반영해 `main`에 머지하면 그 회차가 끝나고 다음 과제가 올라옵니다. 머지하기 전에는 새 과제가 쌓이지 않습니다.
- 회차별 리뷰는 각 PR과 `docs/days/`의 리뷰 파일에서 볼 수 있습니다.
- 한 회차는 약 1시간 30분~2시간 분량입니다.

## 기술 스택
- 언어: Java 21 (주 언어), Kotlin (보조 언어)
- 프레임워크: Spring Boot
- 빌드: Gradle
- 데이터: MySQL, Redis, JPA, QueryDSL, Flyway
- 테스트: JUnit, Testcontainers
- 개발 환경: VS Code + Dev Container (Docker)

## 폴더 구조
```
java-kotlin-springboot/
├─ .claude/         루틴 전용 설정 (클라우드에서 라이브러리를 받는 Gradle 설정)
├─ .devcontainer/   개발 환경 설정 (VS Code Dev Container)
├─ docs/            로드맵, 회차별 과제와 리뷰, 진행 기록
├─ java/            Java + Spring Boot 앱 (포트 8080)
└─ kotlin/          Kotlin + Spring Boot 앱 (19회에 추가, 포트 8081)
```

## 실행 방법
1. Docker Desktop을 켭니다.
2. VS Code로 이 폴더를 열고 **Reopen in Container**를 누릅니다.
3. VS Code 터미널에서 실행합니다.
   - 전체 테스트: `./gradlew test`
   - Java 앱 실행: `./gradlew :java:bootRun` → http://localhost:8080
