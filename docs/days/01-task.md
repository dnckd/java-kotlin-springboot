# 1회. Java 첫걸음과 금액 다루기
> 단계: 1단계 Java 기초 · 예상 시간: 1시간 30분~2시간

## 오늘의 목표
Dev Container 안에서 테스트를 돌리는 흐름을 익히고, 주어진 테스트를 하나씩 통과시키면서 금액을 다루는 값 객체 `Money`를 만든다.

## 배울 것
- 정적 타입: 변수, 매개변수, 반환값의 타입을 코드에 적는다. 타입이 맞지 않으면 실행하기 전에 컴파일 단계에서 에러가 난다.
- 기본 타입과 참조 타입: `long`은 값을 직접 담고 `null`이 될 수 없다. `Long`, `String`, `Money`는 객체를 가리키고 `null`이 될 수 있다. `int`는 약 21억까지만 담는다.
- `String`: 문자열은 불변이다. `"가".concat("나")`는 원래 문자열을 바꾸지 않고 새 문자열을 돌려준다. `Money`도 이 방식으로 만든다.
- 메서드: 매개변수와 반환 타입, 생성자, 모든 클래스가 물려받는 `toString()`을 다시 정의하기(`@Override`)
- 컴파일: `javac`가 `.java` 파일을 바이트코드(`.class`)로 바꾸고, JVM이 그것을 실행한다. Gradle은 컴파일과 테스트를 한 번에 해 준다.
- JUnit 단위 테스트: `@Test`, `assertEquals`, `assertThrows`
> Laravel과 비교: `./gradlew test`는 `php artisan test`, `build.gradle`은 `composer.json`과 비슷한 역할이다. PHP의 타입 선언은 실행할 때 검사되지만, Java의 타입은 컴파일할 때 검사된다.

## 할 일
1. Dev Container에서 테스트 돌려 보기
   - VS Code로 저장소를 열고 **Reopen in Container**를 누른 뒤, 터미널에서 `./gradlew test`를 실행한다.
   - 처음에는 `Money` 클래스가 없어서 **컴파일 에러(`cannot find symbol`)가 나는 것이 정상**이다. 에러 메시지에서 파일 이름과 줄 번호를 찾아 읽어 본다.
   - 이 테스트만 돌리기: `./gradlew :java:test --tests '*MoneyTest'`
   - 결과 보고서: `java/build/reports/tests/test/index.html`. 터미널에서 한글 테스트 이름이 `?`로 깨져 보이면 보고서나 VS Code의 테스트 탭에서 본다.

2. 금액 값 객체 `Money` 만들기
   - 위치: `java/src/main/java/com/example/practice/domain/Money.java`
   - `new Money(금액)`으로 만든다. 금액은 원 단위 정수이고 `long`으로 다룬다. 21억 원이 넘어도 계산할 수 있어야 한다.
   - `amount()`는 금액을 돌려준다. `getAmount()`처럼 `get`을 붙이는 관례도 있지만, 2회에서 배울 `record`와 모양을 맞추려고 `amount()`를 쓴다.
   - 음수 금액은 만들 수 없다. `IllegalArgumentException`을 던진다.
   - `plus(Money)`는 두 금액을 더한 새 `Money`를 돌려준다.
   - `times(int)`는 금액에 수량을 곱한 새 `Money`를 돌려준다. 수량이 음수면 `IllegalArgumentException`을 던진다. 금액이 0원이어도 마찬가지다.
   - 불변: `plus`나 `times`를 불러도 원래 객체의 금액은 바뀌지 않는다.
   - `toString()`은 `1,234,567원`처럼 세 자리마다 쉼표를 찍고 `원`을 붙인다.

   테스트 코드: `java/src/test/java/com/example/practice/domain/MoneyTest.java`
   - 테스트를 한꺼번에 통과시키려 하지 말고, 하나씩 통과시키면서 실행해 본다.

3. 직접 만든 테스트 1개 이상 추가하기
   - `MoneyTest` 맨 아래에 추가하거나 새 테스트 파일을 만든다.
   - 예: `plus`와 `times`를 이어서 부르는 계산, `double`로 `0.1 + 0.2`를 계산해서 `0.3`과 같은지 확인해 보기(면접 포인트와 연결)

4. 커밋하고 push하기

## 완료 기준
- [ ] `./gradlew test` 통과 (`MoneyTest` 12개 포함)
- [ ] 직접 만든 테스트 1개 이상 추가
- [ ] 커밋하고 push

## 힌트 (막힐 때 하나씩 펼치기)
<details><summary>힌트 1: Money는 무엇을 가지고 있고, 잘못된 값은 어디서 막아야 할까?</summary>

- `Money`는 금액 하나만 가진 작은 클래스다.
- 잘못된 금액은 객체가 만들어지는 순간, 즉 생성자에서 막는다. `plus`와 `times`도 결과를 새 `Money`로 만들면 같은 검사를 거치므로 음수 금액이 생길 길이 없어진다.
- 수량은 다르다. `0원 × -1`의 결과는 0원이라서 생성자 검사를 통과한다. 메서드로 들어온 입력값이 그 자체로 잘못됐는지는 따로 확인해야 한다.
- 불변으로 만들려면 계산하는 메서드가 자기 필드를 바꾸지 않고 새 객체를 만들어 돌려주면 된다. `String`의 `concat`과 같다.
</details>

<details><summary>힌트 2: 어떤 문법과 API를 쓰면 될까?</summary>

- 필드에 붙이는 `private`(밖에서 직접 못 건드림)와 `final`(한 번 정하면 못 바꿈)
- 예외 던지기: `throw new IllegalArgumentException("이유")`
- `toString()`은 모든 클래스가 `Object`에게서 물려받는 메서드다. 같은 이름으로 다시 정의하고 `@Override`를 붙인다.
- 숫자에 쉼표 찍기: `String.format`의 `%,d`를 찾아본다. 쉼표 모양은 나라 설정(`Locale`)에 따라 점이 되기도 하니 `Locale.KOREA`를 넘기는 방법도 같이 본다.
- `assertThrows(예외 클래스, () -> 실행할 코드)`는 람다 안의 코드가 그 예외를 던져야 통과한다.
</details>

<details><summary>힌트 3: 의사코드로 보면?</summary>

```
클래스 Money
  필드 amount: long, 한 번 정하면 못 바꿈

  생성자(amount)
    amount가 0보다 작으면 IllegalArgumentException
    필드에 저장

  amount()          → 필드 값
  plus(other)       → new Money(내 금액 + other의 금액)
  times(quantity)
    quantity가 0보다 작으면 IllegalArgumentException
    → new Money(내 금액 × quantity)
  toString()        → 쉼표를 찍은 금액 + "원"
```
</details>

## 면접 포인트
- 금액을 `double`로 다루면 안 되는 이유는 무엇이고, 대신 무엇을 쓰는가?
- 기본 타입(`long`)과 참조 타입(`Long`)은 무엇이 다르고, 각각 언제 쓰는가?
- Java 코드는 어떤 과정을 거쳐 실행되는가? (컴파일, 바이트코드, JVM)

## 더 해보기 (선택)
- `minus`(빼기)를 만들고, 결과가 음수가 될 때 어떻게 할지 정해서 테스트로 표현하기. 3회의 할인 계산에서 다시 나온다.
- `long` 범위를 넘는 계산은 어떻게 될까? `Math.addExact`, `Math.multiplyExact`를 찾아보고, 넘칠 때 예외가 나게 해 보기.
- `price.plus(null)`을 부르면 어떤 예외가 날까? 어떤 예외가 나는 것이 좋을지 정해서 테스트로 표현하기(`Objects.requireNonNull`).
