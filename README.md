# 🚀 청년 취업 역량 증진 길라잡이: 길라JOB

당신의 커리어 여정에 든든한 나침반이 되어줄 **길라JOB**입니다. 길라JOB은 당신의 가능성을 발견하고, 꿈의 직무를 향한 최적의 경로를 제시합니다.

## ✨ 주요 기능

- **AI 기반 심층 역량 분석 (Deep Competency Analysis)**
  : 이력서와 프로필 정보를 기반으로 사용자의 현재 역량을 정밀하게 분석합니다.

- **데이터 기반 직무 적합도 진단 (Data-driven Job Fitness Diagnosis)**
  : NCS(국가직무능력표준)과 커리어넷 직무백과 등의 데이터를 기반으로 희망 직무에서 요구하는 역량과 사용자 역량의 일치도를 상세 리포트로 제공하여 전략적인 준비를 가능하게 합니다.

- **개인화된 성장 경로 설계 (Personalized Career Roadmap)**
  : 역량 분석 결과를 바탕으로, 목표 직무에 도달하기 위한 최적의 학습 경로를 제시합니다. 필요한 자격증, 추천 강의, 관련 프로젝트 등 구체적이고 실행 가능한 액션 플랜을 추천합니다.

- **지능형 채용 공고 추천 (Intelligent Job Matching)**
  : 분석된 사용자의 역량과 '사람인' API를 통해 수집된 채용 공고 데이터를 매칭하여, 가장 적합한 채용공고를 추천합니다.

## 🏁 설치 및 실행

처음 받은 상태에서 로컬로 실행하는 방법입니다. **API 키가 없어도 서버는 켜지고**, 회원가입, 로그인, 이력서 작성을 써볼 수 있습니다.

화면은 별도 저장소인 [RoadMap_front](https://github.com/Jimin2123/RoadMap_front)에 있습니다. 이 서버를 먼저 켠 뒤 그쪽 README를 따라 주세요.

### 1. 준비물

- [JDK 21](https://adoptium.net/temurin/releases/?version=21)
- Docker Desktop (MariaDB와 Redis 실행용)

### 2. 받기

```bash
git clone https://github.com/Jimin2123/roadMap_backend.git
cd roadMap_backend
```

### 3. 설정 파일 만들기

견본을 복사합니다. 복사한 파일은 Git에 올라가지 않습니다.

```bash
cp src/main/resources/application-exam.yml src/main/resources/application-dev.yml
```

프로젝트 최상위 폴더에 `.env.dev` 파일을 만들고 아래 내용을 붙여 넣습니다.

```properties
# 데이터베이스
DB_PORT=3306
DB_NAME=roadmap
DB_USER=roadmap
DB_PASSWORD=roadmap
DB_ROOT_PASSWORD=roadmap

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379

# 로그인 토큰 (비밀키는 32자 이상)
TOKEN_ISSUER=roadmap
TOKEN_AUDIENCE=roadmap
JWT_ACCESS_TOKEN_SECRET_KEY=local-only-access-token-secret-key-change-me
JWT_REFRESH_TOKEN_SECRET_KEY=local-only-refresh-token-secret-key-change-me

# 외부 API 키 (없으면 none 그대로 두기)
SARAMIN_API_KEY=none
YOUTH_POLICY_API_KEY=none
OPENAI_API_KEY=none
NCS_CODE_VECTOR_STORE_ID=
E_NCS_SERVICE_KEY=none
CAREER_NET_API_KEY=none
WORK24_TRAINING_API_KEY=none
WORK24_SKILL_UP_API_KEY=none
```

> ⚠️ 위 비밀번호와 토큰 비밀키는 **내 컴퓨터에서만** 쓰는 값입니다. 외부에 공개하는 서버에서는 반드시 바꾸세요.
> 토큰 비밀키는 `openssl rand -hex 32` 로 만들 수 있습니다.

### 4. 데이터베이스와 Redis 켜기

```bash
docker compose -f docker-compose-local.yml --env-file .env.dev up -d
```

### 5. 서버 켜기

```bash
./gradlew bootRun
```

Windows에서는 `gradlew.bat bootRun` 을 사용합니다.

- 로그에 `Started RoadMapApplication` 이 나오면 켜진 것입니다. **`80% EXECUTING` 에서 멈춰 보이는 것은 정상**입니다. 서버가 실행 중이라는 뜻입니다.
- 테이블과 기준 데이터(산업, 직무, 지역, 자격증)는 처음 실행할 때 자동으로 들어갑니다. SQL을 직접 실행할 필요가 없습니다.
- API 문서: <http://localhost:8080/api-docs>

### 6. 끄기

서버는 `Ctrl + C` 로 끕니다. 데이터베이스와 Redis는 아래 명령으로 끄며, 저장된 데이터는 `docker/` 폴더에 남습니다.

```bash
docker compose -f docker-compose-local.yml --env-file .env.dev down
```

### 외부 API 키

쓰고 싶은 기능의 키만 발급받아 `.env.dev` 에 넣고 서버를 다시 켜면 됩니다.

| 기능 | 환경변수 | 발급처 |
| :--- | :--- | :--- |
| 메인 채용공고 | `SARAMIN_API_KEY` | [사람인 API](https://oapi.saramin.co.kr) |
| 청년 정책 | `YOUTH_POLICY_API_KEY` | [온통청년](https://www.youthcenter.go.kr) |
| AI 역량 진단 | 아래 참고 | |
| 훈련과정 조회 (API만 있고 화면 없음) | `WORK24_TRAINING_API_KEY`, `WORK24_SKILL_UP_API_KEY` | [고용24](https://www.work24.go.kr) |

**AI 역량 진단**에는 다음이 모두 필요합니다.

1. `OPENAI_API_KEY`: [OpenAI](https://platform.openai.com) 키. **유료**이며 크레딧이 없으면 진단이 실패합니다.
2. `NCS_CODE_VECTOR_STORE_ID`: OpenAI에 NCS 직무 자료를 올려 만든 Vector Store의 ID (`vs_` 로 시작). **자료 파일은 이 저장소에 없으므로** 직접 준비해야 합니다.
3. `E_NCS_SERVICE_KEY`: 공공데이터포털에서 [국가직무능력표준 정보](https://www.data.go.kr/data/15157547/openapi.do) 활용신청 후 받은 키
4. `SARAMIN_API_KEY`, `CAREER_NET_API_KEY`: 추천 공고와 [커리어넷](https://www.career.go.kr) 직업 정보용

> 현재 NCS 주소와 OpenAI 호출 방식은 2026년 12월에 바꾼 것으로, 실제 키로 진단을 끝까지 실행한 확인은 아직 하지 못했습니다.

### 문제가 생기면

| 증상 | 해결 |
| :--- | :--- |
| `Secret key must be at least 32 characters` | `.env.dev` 를 읽지 못했거나 토큰 비밀키가 32자보다 짧습니다. 파일이 프로젝트 최상위 폴더에 있는지 확인하세요. |
| `Property: jwt.issuer`, `jwt.access` 오류 | 3단계의 `application-dev.yml` 복사를 빠뜨렸습니다. |
| `Connection refused` | 4단계의 데이터베이스가 켜졌는지 `docker ps` 로 확인하세요. 처음 켤 때는 준비에 몇십 초 걸릴 수 있습니다. |
| `Access denied for user` | 데이터베이스를 만든 뒤 비밀번호를 바꾼 경우입니다. 처음 값으로 되돌리세요. |
| `port is already allocated` | 3306이면 `.env.dev` 의 `DB_PORT` 를 3307 등으로 바꾸세요. 6379면 이미 켜진 Redis를 끄세요. |
| 메인에 `공고 없음` | `SARAMIN_API_KEY` 가 없거나 잘못되었습니다. |

## 🔧 기술 스택

### Main Tech Stack

| 구분         | 기술                | 설명                                |
| :----------- | :------------------ | :---------------------------------- |
| **Backend**  | Java 21             | 메인 프로그래밍 언어                |
|              | Spring Boot 3.4.4   | 애플리케이션 프레임워크             |
|              | Spring Web          | RESTful API 및 웹 애플리케이션 개발 |
|              | Spring Data JPA     | ORM을 통한 데이터베이스 연동        |
|              | Spring Security     | 인증 및 인가 처리                   |
|              | JWT (jjwt)          | JSON Web Token을 이용한 사용자 인증 |
| **Database** | MariaDB             | 주 데이터베이스                     |
|              | Redis               | 캐싱 및 Refresh Token 저장          |
| **Testing**  | JUnit 5             | 자바 애플리케이션 단위 테스트       |
| **API Docs** | Springdoc (Swagger) | API 문서 자동화                     |
| **Build**    | Gradle              | 빌드 및 의존성 관리 도구            |
| **Etc**      | Lombok              | 보일러플레이트 코드 감소            |
|              | Jsoup               | HTML 파싱 라이브러리                |
|              | Jackson             | XML/JSON 데이터 처리                |

### External APIs

| API                        | 용도                                                          |
| :------------------------- | :------------------------------------------------------------ |
| **Spring AI**              | 스프링 애플리케이션에 AI 기능을 쉽게 통합하기 위한 라이브러리 |
| **OpenAI**                 | ChatGPT 모델을 활용한 AI 기능 구현                            |
| **사람인 (Saramin)**       | 채용 공고 정보 조회                                           |
| **Work24**                 | 고용 정보 및 일자리 데이터 조회                               |
| **Q-Net**                  | 국가기술자격 정보 및 시험 일정 조회                           |
| **CareerNet**              | 직업 및 진로 정보 조회                                        |
| **NCS (국가직무능력표준)** | 직무 기술 및 역량 정보 조회                                   |
| **YouthPolicy**            | 청년 지원 정책 정보 조회                                      |

## 📂 프로젝트 구조

```
src/
├── main/
│   ├── java/com/shingu/roadmap/
│   │   ├── apis/          # 외부 API 연동
│   │   │   ├── careernet/
│   │   │   ├── ncs/
│   │   │   ├── openai/
│   │   │   ├── qnet/
│   │   │   ├── saramin/
│   │   │   ├── work24/
│   │   │   └── youthPolicy/
│   │   ├── auth/          # 인증 및 인가 (JWT)
│   │   ├── common/        # 공통 모듈 (예외 처리, DTO 등)
│   │   ├── member/        # 회원 관련 기능
│   │   ├── policy/        # 정책 관련 기능
│   │   ├── resume/        # 이력서 관련 기능
│   │   ├── security/      # Spring Security 설정
│   │   ├── task/          # 직무 및 채용 공고
│   │   └── training/      # 교육 및 훈련
│   └── resources/         # application.yml, 정적 파일
├── test/                  # 테스트 코드
├── build.gradle           # 프로젝트 의존성 및 빌드 설정
└── README.md              # 프로젝트 소개
```
