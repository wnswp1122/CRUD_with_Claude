# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# 빌드
./gradlew build

# 테스트 전체 실행
./gradlew test

# 단일 테스트 클래스 실행
./gradlew test --tests "com.example.board.BoardServiceTest"

# 단일 테스트 메서드 실행
./gradlew test --tests "com.example.board.BoardServiceTest.save"

# 애플리케이션 실행 (H2 인메모리 DB, 포트 8080)
./gradlew bootRun
```

## 아키텍처

**Spring Boot 3.4 / Java 21 / Thymeleaf MVC 게시판**

```
Controller → BoardService (interface) → BoardServiceImpl → BoardRepository (JpaRepository)
```

- **컨트롤러**: `BoardController` — URL `/board/**`, Thymeleaf 뷰 반환, `@Valid` + `BindingResult`로 폼 검증
- **서비스**: `BoardService` (인터페이스) / `BoardServiceImpl` (구현체) — `@Transactional(readOnly=true)` 기본, 쓰기 메서드에만 `@Transactional` 추가
- **엔티티**: `Board` — Lombok `@Getter @Setter @NoArgsConstructor`, JPA Auditing(`createdAt`, `updatedAt` 자동), `updateFrom(Board)` 메서드로 필드 갱신 캡슐화
- **예외**: `BoardException` (추상 기반) → `BoardNotFoundException` 확장. `GlobalExceptionHandler`는 `BoardException`만 처리하므로 새 예외 추가 시 핸들러 수정 불필요
- **DB**: H2 인메모리 (`ddl-auto=create-drop`), H2 콘솔 `/h2-console` 접근 가능

## 테스트 구조

- `BoardServiceTest` — `@ExtendWith(MockitoExtension.class)`, `@InjectMocks BoardServiceImpl` (Spring 컨텍스트 없음)
- `BoardControllerTest` — `@WebMvcTest`, `@MockitoBean BoardService` (인터페이스 목킹)

## 주요 설계 결정

- `BoardService`는 인터페이스이므로 새 구현체(`CachedBoardServiceImpl` 등) 추가 시 컨트롤러 수정 불필요
- 수정 로직은 `Board.updateFrom()`에 위임 — 필드 추가 시 서비스 코드 변경 없이 엔티티만 수정
- 새 `BoardException` 하위 클래스는 `HttpStatus`를 생성자에서 지정하며, 뷰 이름은 `error/{status코드}` 규칙으로 자동 결정
