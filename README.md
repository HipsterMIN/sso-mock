# SMEP SSO Mock Server

## 프로젝트 개요
이 프로젝트는 **SMEP SSO (Single Sign-On)** 시스템의 Mock Server 구현체입니다.
Spring Boot 기반으로 작성되었으며, JWT를 이용한 인증 및 인가 처리를 시뮬레이션합니다.

## 기술 스택
- **Java**: 21
- **Framework**: Spring Boot 3.5.9
- **Build Tool**: Gradle (Kotlin DSL)
- **Database**: H2 (In-memory)
- **Template Engine**: Thymeleaf
- **Security**: Spring Security, JWT (JSON Web Token)

## 주요 기능
- **로그인 페이지**: Thymeleaf를 이용한 커스텀 로그인 폼
- **JWT 발급 및 검증**: `io.jsonwebtoken` 라이브러리 사용
- **Mock 인증**: 테스트용 사용자 계정 및 인증 로직 제공

## 실행 방법
1. 프로젝트 루트 디렉토리에서 다음 명령어를 실행하여 빌드합니다.
   ```bash
   ./gradlew build
   ```
2. 애플리케이션을 실행합니다.
   ```bash
   ./gradlew bootRun
   ```

## 프로젝트 구조
```
src/main/java/kr/go/smes/sso
├── config       # Security 및 App 설정
├── controller   # Web 및 API 컨트롤러
├── domain       # Entity 및 DTO
├── jwt          # JWT 유틸리티 및 필터
├── repository   # JPA Repository
├── service      # 비즈니스 로직
└── SsoMockServerApplication.java # 메인 클래스
```
