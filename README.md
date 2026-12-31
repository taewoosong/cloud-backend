# cloud-backend

팀원의 이름, 나이, MBTI를 등록하고 ID로 조회하는 Spring Boot API입니다. EC2에서 애플리케이션을 실행하고 회원 데이터는 RDS MySQL에 저장합니다. **Spring Boot를 재시작한 뒤에도 기존 회원을 다시 등록하지 않고 조회할 수 있음을 확인했습니다.**

## 배포 정보 및 과제 증빙

| 단계 | 확인 항목 | 결과 |
| --- | --- | --- |
| Lv0 | [AWS Budgets 설정](docs/images/aws-budget.png) | 월 100 USD, 실제 비용 80% 초과 시 이메일 알림 |
| Lv1 | EC2 퍼블릭 IPv4 | `3.34.144.53` |
| Lv1 | [http://3.34.144.53:8080/actuator/health](http://3.34.144.53:8080/actuator/health) | `status`가 `UP` |
| Lv2 | [http://3.34.144.53:8080/actuator/info](http://3.34.144.53:8080/actuator/info) | [팀 이름 출력](docs/images/actuator-info.png) |
| Lv2 | [RDS 인바운드 규칙](docs/images/rds-inbound.png) | TCP 3306의 소스를 EC2 보안 그룹으로 제한 |
| Lv2 | [회원 저장 결과](docs/images/rds-members.png) | RDS에서 회원 ID 1 확인 |

> 2026년 12월 31일 실습 시점의 주소입니다. 실습용 인스턴스를 중지하면 접속할 수 없으며, 다시 시작하면 퍼블릭 IP가 바뀔 수 있습니다.

## Lv0 · AWS 비용 알림

AWS Budgets에 월별 비용 예산 `Monthly-Budget`을 만들었습니다. 실제 지출이 월 예산 100달러의 80%인 **80달러를 초과**하면 인증된 이메일로 알림을 받습니다. 이 설정만으로 리소스가 자동 중지되지는 않습니다.

![월 예산 100달러, 실제 비용 80% 초과 알림과 이메일 인증 상태](docs/images/aws-budget.png)

## Lv1 · EC2 배포와 회원 API

### 네트워크 및 실행 환경

서울 리전(`ap-northeast-2`)의 VPC `my-vpc`에 퍼블릭 서브넷 2개와 프라이빗 서브넷 2개를 구성했습니다. 퍼블릭 서브넷의 EC2에서 실행한 Spring Boot 서버가 8080 포트로 요청을 받습니다.

```mermaid
flowchart TD
    client["브라우저 · Postman"] -->|"HTTP 8080"| app["EC2 · Spring Boot"]
    app -->|"IAM 역할로 설정 조회"| ssm["Parameter Store"]
    app -->|"JDBC 3306"| db["RDS · MySQL"]
    ide["IntelliJ Database"] -->|"SSH 22"| tunnel["같은 EC2의 SSH 터널"]
    tunnel -->|"TCP 3306"| db
```

- **애플리케이션** — Java 17, Spring Boot 4.2.1, Gradle, Spring Web MVC, Spring Data JPA, Validation, Actuator
- **운영 환경** — Amazon Linux 2023, Amazon Corretto 17, RDS MySQL 8.4.13, Spring Cloud AWS 4.3.0-M2

| 프로필 | 데이터베이스 | Hibernate `ddl-auto` | 애플리케이션 로그 |
| --- | --- | --- | --- |
| `local` | H2 인메모리 | `create-drop` | DEBUG |
| `prod` | RDS MySQL | `validate` | INFO |

### API 사용 예시

| 메서드 | 경로 | 기능 | 성공 응답 |
| --- | --- | --- | --- |
| POST | `/api/members` | 회원 생성 | `201 Created` |
| GET | `/api/members/{id}` | 회원 단건 조회 | `200 OK` |
| GET | `/actuator/health` | 애플리케이션 상태 확인 | `200 OK` |
| GET | `/actuator/info` | 애플리케이션 정보 확인 | `200 OK` |

**회원 생성** · `POST /api/members` · `Content-Type: application/json`

```json
{
  "name": "테스트",
  "age": 32,
  "mbti": "INTJ"
}
```

**단건 조회** · 생성 응답의 `id`가 1이면 `GET /api/members/1`을 호출합니다.

```json
{
  "id": 1,
  "name": "테스트",
  "age": 32,
  "mbti": "INTJ"
}
```

이름은 공백일 수 없고, 나이는 1 이상이어야 합니다. MBTI는 16개 유형 중 하나를 입력합니다. 등록되지 않은 MBTI를 전송하면 `400 Bad Request`, 존재하지 않는 회원을 조회하면 `404 Not Found`와 함께 `존재하지 않는 회원입니다.`를 반환합니다.

### 요청 로그와 예외 처리

회원 컨트롤러 메서드에 진입하면 요청 본문을 제외하고 HTTP 메서드와 경로를 INFO로 기록합니다. `GlobalExceptionHandler`는 `CustomException`을 처리할 때 메시지와 스택 트레이스를 ERROR로 기록하고, 클라이언트에는 해당 오류의 HTTP 상태와 메시지를 반환합니다.

```text
[API - LOG] POST /api/members
[API - LOG] GET /api/members/1
```

## Lv2 · RDS 연결과 설정 관리

### 데이터베이스 접근 경로

RDS는 퍼블릭 서브넷 두 개로 구성한 `test-rds-subnet-group`에 배치하고 **퍼블릭 액세스는 비활성화**했습니다. 로컬 PC의 IntelliJ에서는 EC2를 경유하는 SSH 터널로 MySQL에 접속했습니다.

| 대상 보안 그룹 | 유형 | 포트 | 허용한 소스 |
| --- | --- | --- | --- |
| `test-rds-sg` | MySQL/Aurora · TCP | 3306 | `test-ec2-sg` (`sg-0e63a145f3fa0ae6e`) |

아래 화면에서 상단의 EC2 보안 그룹 ID와 하단의 인바운드 규칙 소스가 일치합니다.

![RDS 보안 그룹의 유일한 인바운드 규칙과 EC2 보안 그룹 ID](docs/images/rds-inbound.png)

### Parameter Store와 IAM

EC2에 연결한 `cloud-backend-ec2-role`에 프로젝트 경로를 조회하는 `ssm:GetParametersByPath` 권한을 부여했습니다. 운영 프로필이 시작되면 `spring.config.import`로 아래 값을 읽습니다.

| 파라미터 이름 | 유형 | 사용 위치 |
| --- | --- | --- |
| `/config/cloud-backend/DB_URL` | String | MySQL JDBC URL |
| `/config/cloud-backend/DB_USERNAME` | String | DB 사용자 이름 |
| `/config/cloud-backend/DB_PASSWORD` | SecureString | DB 인증 |
| `/config/cloud-backend/team-name` | String | 공개 응답의 `app.team-name` |

`application-prod.yaml`의 설정 일부입니다. DB 접속 정보는 데이터소스에 전달하고 공개할 팀 이름만 `info.app`에 추가했습니다.

```yaml
spring:
  config:
    import: "aws-parameterstore:/config/cloud-backend/"
  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}

info:
  app:
    team-name: ${team-name}
```

**Actuator 검증** · [GET /actuator/info](http://3.34.144.53:8080/actuator/info)에서 `app.team-name`이 `cloud-backend`로 표시되는 것을 확인했습니다.

![EC2 주소와 Actuator의 team-name 출력 결과](docs/images/actuator-info.png)

### 데이터 영속성 검증

1. Postman으로 회원을 등록하고 응답에서 ID 1을 확인했습니다.
2. IntelliJ에서 아래 쿼리로 RDS에 저장된 회원을 확인했습니다.
3. EC2에서 Spring Boot 프로세스를 종료한 뒤 `prod` 프로필로 다시 실행했습니다.
4. 추가 등록 없이 `GET /api/members/1`로 같은 회원을 조회했습니다.

```sql
SELECT * FROM cloudbackend.members;
```

![RDS 조회 결과에 저장된 테스트 회원 1명](docs/images/rds-members.png)

## 실행 방법

### 로컬 · Windows PowerShell

JDK 17을 설치한 뒤 프로젝트 루트에서 실행합니다. 로컬 프로필은 H2를 사용하므로 AWS 접속 정보가 필요하지 않습니다.

```powershell
.\gradlew.bat bootRun --args="--spring.profiles.active=local"
```

[로컬 상태 확인](http://localhost:8080/actuator/health)에서 `status`가 `UP`인지 확인합니다.

### EC2 · 운영 프로필

먼저 RDS에 `cloudbackend` 데이터베이스를 준비하고 위의 파라미터 4개와 EC2 역할을 설정합니다. 로컬 PowerShell에서 JAR을 빌드하고, 현재 EC2 주소와 키 파일 경로를 입력해 전송합니다.

```powershell
.\gradlew.bat clean bootJar
$ec2Ip = Read-Host "EC2 public IPv4"
$keyPath = Read-Host "PEM file path"
scp -i "$keyPath" .\build\libs\cloud-backend-0.0.1-SNAPSHOT.jar "ec2-user@${ec2Ip}:~/app-prod.jar"
ssh -i "$keyPath" "ec2-user@${ec2Ip}"
```

기본 설정인 `validate`는 기존 테이블 구조를 검사합니다. 이번 실습에서는 테이블이 없는 빈 DB에서만 최초 한 번 아래 옵션으로 `members` 테이블을 생성했습니다.

```bash
java -jar ~/app-prod.jar --spring.profiles.active=prod --spring.jpa.hibernate.ddl-auto=update
```

테이블을 확인한 후 실행 중인 프로세스를 `Ctrl+C`로 종료합니다. 이후에는 아래 명령으로 실행합니다.

```bash
java -jar ~/app-prod.jar --spring.profiles.active=prod
```

## 트러블슈팅

| 증상 | 원인과 해결 |
| --- | --- |
| IntelliJ에서 MySQL 연결 시간 초과 | 로컬 PC에서 RDS에 직접 연결을 시도했습니다. DB 호스트는 RDS 엔드포인트로 두고 SSH 호스트에 EC2의 현재 퍼블릭 IP를 지정했습니다. |
| RDS 암호 변경 후 `Access denied` | RDS와 Parameter Store에 저장된 암호가 달랐습니다. `DB_PASSWORD`를 새 값으로 갱신하고 같은 JAR을 재실행해 연결을 복구했습니다. |
