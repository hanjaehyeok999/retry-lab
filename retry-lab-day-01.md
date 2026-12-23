# [Retry Lab #01] Spring Boot 프로젝트 설정과 첫 API 구현

2026.12.18 · Spring Boot 4.2.0 / Java 21 / Gradle

## 01. 프로젝트를 시작하게 된 계기

개인 프로젝트를 하나 만들어야겠다는 생각은 꽤 오래 했다. 막상 시간이 나면 뭘 만들지, 어떤 언어를 쓸지 고민하다가 그날도 코드는 한 줄 못 쓰고 끝났다.

일본에서 개발자로 일할 준비를 하면서 이력서에 쓴 경험을 코드로도 보여 주고 싶었다. 통신 주문과 개통 업무를 해 왔지만 회사에서 작성한 코드를 개인 GitHub에 올릴 수는 없었다. 내가 직접 만든 프로젝트를 열어 놓고 왜 이렇게 구현했는지 설명할 수 있으면 좋겠다는 생각이 들었다.

이번에는 주제를 고르는 데 시간을 다 쓰지 않으려고 그날 오후에 바로 개발 환경부터 잡기로 했다.

### 왜 주문 재시도를 주제로 골랐나

평소 다루던 주문 업무에서 한 가지 상황을 골랐다. 주문 버튼을 눌렀는데 화면이 한참 동안 그대로라면, 나라도 한 번 더 누를 것 같았다.

주문은 저장됐는데 고객이 응답을 받기 전에 연결이 끊겼다고 가정해 보자. 고객이 주문 버튼을 다시 누르면 같은 주문이 두 번 들어갈 수도 있다. 그렇다고 같은 상품을 두 번 주문하는 걸 전부 막을 수도 없다.

그럼 주문 내역이 똑같을 때, 앞선 요청을 다시 보낸 건지 같은 상품을 하나 더 산 건지 서버는 어떻게 구분할까?

이 질문을 직접 코드로 풀어 보기로 했다. 프로젝트 이름은 **Retry Lab**으로 정했다. 처음에는 중복 주문이 생기는 상황을 재현하고, 이후에는 같은 주문의 재시도에 동일한 키를 붙여 결과가 어떻게 달라지는지 비교해 볼 계획이다.

개발 과정도 같이 기록하기로 했다. 특히 내가 뭘 예상했고 실제로는 어떤 결과가 나왔는지 남겨 두고 싶었다.

주문 로직에 들어가기 전에 요청 하나가 컨트롤러까지 들어와서 어떤 응답으로 돌아가는지 확인해 보기로 했다. DB 없이도 실행할 수 있도록 `GET /api/health`부터 만들었다.

## 02. IntelliJ와 Gradle, Groovy DSL

평소에는 Eclipse를 쓰다가 이번에 처음 IntelliJ IDEA를 설치했다. 새 프로젝트 화면에서 개발 언어를 Java로 선택하고 빌드 도구를 Gradle로 골랐더니 Kotlin과 Groovy 중 하나를 또 고르라고 했다.

처음엔 Java로 개발하는데 Groovy까지 배워야 하나 싶었다. 어떤 파일에 쓰는 설정인지 보니 이해가 됐다.

| 선택한 항목 | 실제로 작성하는 내용 |
|---|---|
| Java 21 | 컨트롤러와 DTO 같은 애플리케이션 코드 |
| Gradle · Groovy DSL | `build.gradle`에 의존성과 빌드 방법 정의 |
| YAML | `application.yaml`에 애플리케이션 설정 작성 |

Maven에서 `pom.xml`에 적는 의존성을 Gradle에서는 빌드 스크립트에 작성한다. 이 스크립트를 작성하는 문법이 Gradle DSL이다. Groovy DSL을 고르면 `build.gradle`, Kotlin DSL을 고르면 `build.gradle.kts`를 쓴다.

프로젝트 생성 시 Spring Web, Lombok, Validation, Spring Boot DevTools를 추가했다. 빌드 설정을 처음 자세히 들여다보게 된 건 생성 직후부터였다.

## 03. JDK 17과 21 빌드 오류 해결

```text
Failed to calculate the value of task ':compileJava' property 'javaCompiler'.
Cannot find a Java installation on your machine (...) matching:
{languageVersion=17, ...}
```

Java 21을 쓸 생각으로 프로젝트를 만들었는데 로그에는 17이 찍혀 있었다. Gradle의 `toolchain`은 컴파일 같은 작업에 어떤 JDK를 사용할지 지정한다. IntelliJ에서 프로젝트 JDK를 골랐더라도 빌드 스크립트가 17을 요청하면 Gradle은 그 조건에 맞는 JDK를 찾는다.

이번 프로젝트에서 사용할 설정은 다음과 같다.

```groovy
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}
```

JDK 설정을 확인하고 다시 빌드하니 성공했다. 이후 테스트 로그에서도 `using Java 21.0.2`를 확인했다.

## 04. 첫 서버 실행과 404 오류

서버를 띄우고 처음 접속한 주소는 `http://localhost:8080/`이었다. 결과는 404였다.

```text
No static resource for request '/'.
```

루트 경로에 연결한 화면도, 요청을 처리할 메서드도 없었다. 컨트롤러를 추가하고 이번에는 `/api/health`로 접속했다.

```java
@RestController
@RequestMapping("/api")
public class HealthCheckController {

    @GetMapping("/health")
    public String healthCheck() {
        return "OK";
    }
}
```

브라우저에 그대로 `OK`가 찍혔다.

## 05. Controller와 RestController의 차이

JSP를 쓸 때는 `return "order/orderList";`처럼 문자열을 반환하면 주문 목록 화면이 열렸다. 이번에는 왜 OK라는 글자만 보일까?

일반적인 Spring MVC 설정에서 `@Controller` 메서드가 반환한 문자열은 뷰 이름으로 해석된다. 반면 `@RestController`에서는 `@ResponseBody`가 클래스 전체에 적용돼 반환한 문자열이 응답 본문에 담긴다.

`@GetMapping`의 경로는 어떤 메서드가 요청을 받을지 정한다. 그 메서드가 반환한 문자열을 뷰 이름으로 볼지 응답 본문으로 쓸지는 별개다. 기존에 `@Controller`의 메서드에 붙이던 `@ResponseBody`를 떠올리니 `@RestController`의 역할이 이해됐다.

## 06. JSP와 AJAX의 동작 방식

익숙한 방식으로 생각해 봤다. 이미 열려 있는 `a.jsp`에서 AJAX로 요청을 보내고, 두 메서드 모두 `return "banana";`를 실행한다고 하자. JSP를 찾는 ViewResolver의 경로는 `/WEB-INF/views/`와 `.jsp`로 설정했다고 가정했다.

| 요청 | 컨트롤러 | AJAX로 받는 응답 본문 |
|---|---|---|
| `GET /test` | `@Controller` | `banana.jsp`를 렌더링한 HTML |
| `GET /test2` | `@RestController` | 문자열 `banana` |

여기서 가장 헷갈렸던 부분은 **첫 번째 요청도 브라우저가 알아서 banana.jsp로 이동하지는 않는다는 점**이었다. AJAX로 받은 HTML을 현재 화면에 표시하려면 콜백에서 원하는 위치에 넣어 줘야 한다.



## 07. DTO, 생성자, Lombok

이번엔 상태, 서비스 이름, 응답 생성 시각을 한 번에 보내고 싶었다. 먼저 Lombok을 사용해 응답 DTO를 만들었다.

```java
@Getter
@AllArgsConstructor
public class HealthCheckResponse {
    private String status;
    private String service;
    private LocalDateTime timestamp;
}
```

컨트롤러에서는 기존 메서드의 반환 타입을 바꾸고 생성자에 값을 넘겼다.

```java
@GetMapping("/health")
public HealthCheckResponse healthCheck() {
    HealthCheckResponse response = new HealthCheckResponse(
            "UP", "retry-lab", LocalDateTime.now()
    );
    return response;
}
```

`private`은 세 필드에 붙어 있다. `@AllArgsConstructor`가 만들어 주는 생성자는 기본적으로 `public`이므로 컨트롤러에서 호출할 수 있다. 값을 넣는 건 생성자가 담당했다. 그렇다면 이미 넣어 둔 값을 JSON으로 내보내는 데도 Getter가 필요할까?

## 08. 테스트 실행과 서버 실행의 차이

처음에는 예상대로 컴파일 오류가 났다고 생각했다. 그런데 로그 마지막 두 줄을 다시 보니 이상했다.

```text
BUILD SUCCESSFUL in 30s
:test --tests "com.jaehyeok.retrylab.RetryLabApplicationTests.contextLoads"
```

내가 실행한 건 `RetryLabApplicationTests.contextLoads`였다. 테스트가 끝나면서 실행도 종료됐다. 8080 포트에서 요청을 기다릴 서버를 띄우려면 `RetryLabApplication`의 `main()`을 실행해야 했다.

## 09. Getter 제거 실험과 Jackson 직렬화

헬스 체크 API에서 `@Getter`를 지워 봤다. 필드가 전부 `private`이니 값을 읽을 수 없어서 오류가 날 거라고 예상했다.

서버를 다시 띄우고 크롬 개발자 도구의 네트워크 탭에서 응답을 확인했다.

```http
HTTP/1.1 200 OK

{}
```

생성자에 값도 세 개나 넘겼는데 어디로 사라진 걸까?

### Getter를 하나씩 추가하면 어떻게 될까?

클래스의 `@Getter`는 계속 주석 처리한 채 메서드 하나만 직접 작성했다.

```java
public String getStatus() {
    return status;
}
```

이번에는 `{"status":"UP"}`가 나왔다. 이어서 반환하는 변수는 그대로 두고 메서드 이름만 바꿨다.

```java
public String getServerState() {
    return status;
}
```

나는 여전히 `status`로 나올 줄 알았다. 실제 결과는 달랐다.

| 같은 DTO에서 바꾼 부분 | 응답 본문 |
|---|---|
| Getter를 모두 제거 | `{}` |
| `getStatus()`만 추가 | `{"status":"UP"}` |
| 이름을 `getServerState()`로 변경 | `{"serverState":"UP"}` |

Spring MVC에서는 HTTP 메시지 변환기가 반환 객체를 응답 본문으로 쓴다. 이 프로젝트에서 Java 객체를 JSON으로 변환하는 **직렬화**는 Jackson이 담당한다.

이번 실험에서 Jackson은 공개 Getter의 이름으로 JSON 키를 정하고 메서드가 반환한 값을 읽었다. `getServerState()` 안에서 어느 변수를 읽었는지는 JSON 키에 영향을 주지 않았다.

그렇다면 Getter가 하나도 없을 때 왜 오류가 나지 않았을까? Jackson 3부터는 직렬화할 속성이 없는 객체에서 예외를 발생시키는 `FAIL_ON_EMPTY_BEANS` 옵션이 기본적으로 꺼져 있다. 이번 설정에서는 빈 객체도 정상적으로 직렬화됐다.

앞으로 응답을 테스트할 때는 200인지 확인한 뒤 `status` 같은 필수 속성이 실제로 들어 있는지도 확인해야겠다.

## 10. JsonProperty와 JsonIgnore

직접 만든 Getter를 지우고 Lombok의 `@Getter`를 복구했다. 이번에는 필드에 어노테이션을 두 개 추가했다.

```java
@JsonProperty("service_name")
private String service;

@JsonIgnore
private LocalDateTime timestamp;
```

처음에 `cannot find symbol: class JsonProperty`가 발생했다. 이번엔 실제 컴파일 오류였다. 필요한 import는 `com.fasterxml.jackson.annotation.JsonProperty`였다. IntelliJ에서는 `Alt + Enter`로 추가할 수 있다.

```json
{
  "status": "UP",
  "service_name": "retry-lab"
}
```

`@JsonProperty`로 응답 키를 바꿀 수 있었다. `@JsonIgnore`를 붙인 `timestamp`는 값만 `null`로 올 줄 알았는데 키 자체가 사라졌다. JavaScript에서 확인하면 차이가 더 분명하다.

```javascript
const a = { timestamp: null };
const b = {};

console.log("timestamp" in a); // true
console.log("timestamp" in b); // false
```

값이 있을 때는 보내고 `null`일 때만 빼려면 `@JsonInclude(JsonInclude.Include.NON_NULL)`을 사용할 수 있다.

## 11. Java Record로 리팩토링

실험용 Jackson 어노테이션을 제거하고 응답 DTO를 다음과 같이 바꿨다.

```java
package com.jaehyeok.retrylab.dto;

import java.time.LocalDateTime;

public record HealthCheckResponse(
        String status,
        String service,
        LocalDateTime timestamp
) {}
```

컨트롤러는 그대로 두고 호출했다. 이번에도 `@Getter`가 없는데 세 값이 모두 나왔다.

Java 컴파일러는 record에 `status()`, `service()`, `timestamp()` 같은 접근자를 만들어 준다. Jackson은 record의 구성 요소를 인식하므로 일반 클래스에서 실험했던 `getStatus()`가 없어도 값을 읽을 수 있다.

응답을 만들 때 세 값을 한 번에 넘기고 이후에 바꿀 일도 없어서 이 DTO는 record로 유지하기로 했다. Lombok도 프로젝트에 그대로 뒀다.

## 12. Git 설치 및 첫날 회고

처음에는 브라우저에 `OK`만 찍히면 끝날 줄 알았다. 정작 제일 기억에 남는 건 Getter 이름 한 줄을 바꾸자 응답 키까지 바뀐 일이었다. 앞으로 API 응답에서 값이 빠지면 데이터 조회 결과와 JSON으로 변환되는 과정을 나눠서 확인해 볼 생각이다.

지금 만든 `/api/health`는 요청을 처리할 수 있으면 고정된 `UP`을 반환한다. DB나 Redis의 연결 상태까지 확인하는 기능은 아직 없다.

마지막으로 Windows에 Git을 설치했다. 설치 막바지에 액세스 거부 메시지가 떴지만 `git --version`은 정상적으로 실행됐다. `where git`으로 확인해 보니 실행 파일은 설치할 때 선택한 D드라이브에 있었다. 어떤 작업에서 권한 오류가 났는지는 아직 확인하지 못했다.

다음에는 여기까지 만든 코드를 Git에 커밋하고 주문 등록 API를 만들 예정이다. 이번에는 반대로 클라이언트가 보낸 JSON을 Java 객체로 받는 역직렬화를 다뤄 보려고 한다.

**참고 자료**

- [Gradle · Java Toolchains](https://docs.gradle.org/current/userguide/toolchains.html)
- [Spring MVC · 컨트롤러 반환값 처리](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/return-types.html)
- [Jackson 3 · SerializationFeature와 FAIL_ON_EMPTY_BEANS](https://javadoc.io/static/tools.jackson.core/jackson-databind/3.0.0/tools.jackson.databind/tools/jackson/databind/SerializationFeature.html#FAIL_ON_EMPTY_BEANS)
- [Oracle · Java 21 Record Classes](https://docs.oracle.com/en/java/javase/21/language/records.html)
