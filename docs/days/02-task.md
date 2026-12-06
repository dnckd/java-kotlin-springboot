# 2회. 상품과 주문 상태
> 단계: 1단계 Java 기초 · 예상 시간: 1시간 30분~2시간

## 오늘의 목표
`Money`를 `record`로 바꿔 금액이 같으면 같은 값으로 보게 하고, id로 구분하는 상품 `Product`와 정해진 순서로만 바뀌는 주문 상태 `OrderStatus`를 만든다.

## 배울 것
처음이면 아래 '할 일'을 1번부터 따라가고, 이 목록은 낯선 말이 나올 때 찾아보는 용어집으로 쓴다.
- 클래스와 생성자: 1회 `Money`처럼 생성자에서 잘못된 값을 막으면, 잘못된 객체는 아예 만들어지지 않는다.
- 접근 제어자: `private`(그 클래스 안에서만), 아무것도 안 붙임(같은 패키지 안에서만), `protected`(같은 패키지와 자식 클래스), `public`(어디서나). 필드는 `private`으로 숨기고, 밖에서 쓸 메서드만 `public`으로 연다.
- `final`: 필드에 붙이면 생성자에서 한 번 정한 값을 바꿀 수 없다. 클래스에 붙이면 상속할 수 없다. `final` 필드가 가리키는 객체의 내용까지 막지는 못하니, 필드 타입도 불변(`String`, `Money`)이어야 객체 전체가 불변이 된다.
- `record`: 값을 담는 불변 클래스를 짧게 쓰는 문법이다. `record Money(long amount)`라고 쓰면 `private final` 필드, 생성자, 접근자 `amount()`, `equals`, `hashCode`, `toString`을 만들어 준다. 값 검사는 매개변수 목록 없이 쓰는 생성자(compact constructor)에 둔다.
- `equals`와 `hashCode`: `==`는 같은 객체인지를 보고, `equals`는 같은 값으로 볼지를 정한다. `Object`가 물려주는 기본 `equals`는 `==`와 같다. `equals`를 다시 정의하면 `hashCode`도 같은 기준으로 다시 정의해야 `HashSet`과 `HashMap`이 제대로 동작한다.
  - 값 객체(`Money`)는 값이 같으면 같다. 엔티티(`Product`)는 이름이나 가격이 바뀌어도 같은 상품이라서 id가 같으면 같다.
- 접근자 이름: `record`는 `amount()`처럼 필드 이름을 그대로 쓴다. 일반 클래스는 `getName()`처럼 `get`을 붙이는 관례(JavaBeans)를 많이 쓴다.
- `enum`: 정해진 값만 가질 수 있는 타입이다. 상수마다 생성자로 값을 넘겨 필드를 가질 수 있고, 메서드도 가질 수 있다. `values()`는 모든 상수를 배열로 돌려준다.
- `IllegalArgumentException`과 `IllegalStateException`: 들어온 값이 잘못됐으면 앞의 것을, 값은 맞지만 지금 상태에서 할 수 없는 일이면 뒤의 것을 던진다.
> Laravel과 비교: PHP는 객체를 `==`로 비교하면 속성 값을 비교하지만, Java의 `==`는 PHP의 `===`처럼 같은 객체인지만 본다. Eloquent의 `$a->is($b)`가 기본 키로 같은 모델인지 보는 것처럼, `Product`는 id로 같음을 판단한다.

## 할 일
할 일마다 **만들 것 → 방향 → 확인** 순서로 적었다. 막히면 그 할 일 아래의 힌트를 하나씩 펼친다. 힌트 1은 찾아볼 개념과 문서, 힌트 2는 의사코드다.

| 순서 | 할 일 | 끝나면 통과하는 테스트 |
|---|---|---|
| 1 | 시작 준비 | 없음 (컴파일 에러가 나면 정상) |
| 2 | 테스트를 읽고 껍데기 만들기 | 없음 (컴파일 에러가 테스트 실패로 바뀜) |
| 3 | `Money`를 `record`로 바꾸기 | `MoneyEqualityTest` 5개, 1회 `MoneyTest` 전부 |
| 4 | `Product`: 값과 검사 | `ProductTest` 위쪽 6개 |
| 5 | `Product`: 같은 상품 판단 | `ProductTest` 11개 전부 |
| 6 | `OrderStatus` 만들기 | `OrderStatusTest` 9개 |
| 7 | 직접 만든 테스트 추가하기 | 내가 만든 테스트 |
| 8 | PR 열기 | 전부 |

### 1. 시작 준비
- 만들 것: 최신 `main`에서 시작하는 `task` 브랜치. 이미 맞춰 두었으면 건너뛴다.
- 방향: 1회 PR이 rebase 방식으로 머지되어, `main`에는 같은 내용의 커밋이 다른 해시로 들어갔다. 1회 내용은 모두 `main`에 있고 `task`에는 아직 새 작업이 없으니, `task`를 `main`에서 다시 만든다.
  ```
  git switch main
  git pull
  git switch -C task
  git push --force-with-lease -u origin task
  ```
- 확인: `./gradlew test`를 돌리면 `Product`와 `OrderStatus`를 찾을 수 없다는 컴파일 에러(`cannot find symbol`)가 난다. 아직 만들지 않았으니 정상이다.

<details><summary>힌트 1: 명령마다 무엇을 할까?</summary>

- `git switch -C task`: `task` 브랜치를 지금 위치(`main`)로 다시 만들고 그 브랜치로 옮겨 간다.
- `--force-with-lease`: 원격의 `task`가 내가 마지막으로 받아 본 상태일 때만 덮어쓴다. 모르는 커밋을 지우지 않는 안전한 강제 push다.
- `task`에 내 커밋이 없는데 `main`만 앞서 나갔다면(예: 과제 파일이 고쳐졌을 때), `task`에서 `git pull origin main`만 하면 된다. `task`가 `main` 위치로 그대로 당겨진다.
- 앞으로도 PR을 rebase나 squash로 머지했다면, 다음 회차를 이 순서로 시작한다.
</details>

### 2. 테스트를 읽고 껍데기 만들기
- 만들 것: `Product.java`와 `OrderStatus.java`. 위치는 `Money.java`와 같은 폴더(`java/src/main/java/com/example/practice/domain/`)다. 안에는 테스트가 부르는 생성자, 상수, 메서드의 **이름과 모양만** 둔다.
- 방향:
  - 테스트 파일 세 개(`java/src/test/java/com/example/practice/domain/`의 `MoneyEqualityTest`, `ProductTest`, `OrderStatusTest`)를 열고 **테스트 이름만** 먼저 읽는다. 이름이 이번 회차의 조건 목록이다.
  - 다음으로 테스트 본문에서 내가 만들어야 할 것을 찾는다. `new Product(1L, "키보드", new Money(30_000))`가 보이면 '`long`, `String`, `Money`를 받는 생성자', `keyboard.getId()`가 보이면 '`getId()` 메서드'가 필요하다.
  - 찾은 것을 껍데기로 만든다. 메서드 안은 아무 값이나 돌려주게 둔다(`return 0;`, `return null;`, `return false;`). 이 단계의 목표는 **컴파일만** 되게 하는 것이다.
  - 왜 이것부터 하나: 테스트 파일이 하나라도 컴파일되지 않으면 Gradle은 테스트를 하나도 실행하지 않는다. 컴파일이 되면 에러가 '테스트 실패'로 바뀌고, 그때부터 하나씩 통과시킬 수 있다.
- 확인: `./gradlew test`에서 `cannot find symbol`이 사라지고, `ProductTest > 상품_id가_0_이하면_만들_수_없다() FAILED`처럼 실패한 테스트가 한 줄씩 나온다. 이 단계에서는 실패가 정상이다.
  - 맨 아래에 `Could not generate test report ... Malformed input` 에러가 같이 보이면, 터미널의 언어 설정(로캘) 때문에 한글 이름으로 보고서 파일을 만들지 못한 것이다. 테스트 결과와는 상관없으니 위쪽의 `FAILED` 줄을 본다. 한글 이름이 `?`로 깨져 보이면 VS Code 왼쪽의 테스트 탭(플라스크 모양)에서 실행해 본다.

<details><summary>힌트 1: 테스트 코드는 어떻게 읽을까?</summary>

- 테스트 하나는 보통 세 덩어리이고 빈 줄로 나뉜다: 준비(객체 만들기) → 실행(메서드 부르기) → 확인(`assert…`).
- `assertEquals(기대값, 실제값)`: 두 값이 같아야 통과한다. 객체는 `equals`로 비교한다.
- `assertThrows(예외.class, () -> 코드)`: 화살표 뒤의 코드가 그 예외를 던져야 통과한다. `() -> 코드`는 '나중에 실행할 코드 조각'(람다)이라서, 예외가 테스트 밖으로 새지 않고 `assertThrows`가 받아서 확인한다.
- `assertTrue(식)`, `assertFalse(식)`: 식이 `true`, `false`여야 통과한다. 뒤에 붙은 문자열은 실패했을 때 보여 줄 메시지다.
- `OrderStatusTest` 맨 아래의 `assertCanChange`, `assertCannotChange`는 테스트를 짧게 쓰려고 만든 도우미 메서드다. `canChangeTo`와 `changeTo`를 한 번에 확인한다.
</details>
<details><summary>힌트 2: 껍데기는 어떤 모양일까?</summary>

```
Product.java
  package com.example.practice.domain;   ← Money.java 맨 위와 같은 줄
  public class Product
    생성자 Product(long id, String name, Money price) — 안은 비워 둔다
    getId()    → 0 돌려주기
    getName()  → null 돌려주기
    getPrice() → null 돌려주기

OrderStatus.java
  package com.example.practice.domain;
  public enum OrderStatus
    상수 CREATED, PAID, SHIPPING, DELIVERED, CANCELED
    getDescription()              → null 돌려주기
    canChangeTo(OrderStatus next) → false 돌려주기
    changeTo(OrderStatus next)    → null 돌려주기
```
- VS Code 탐색기에서 `domain` 폴더를 오른쪽 클릭하고 '새 파일'로 `Product.java`를 만들면, Java 확장이 `package` 줄과 클래스 선언을 넣어 주기도 한다. `OrderStatus`는 `class`를 `enum`으로 바꾼다.
</details>

### 3. `Money`를 `record`로 바꾸기
- 만들 것: 금액이 같으면 같은 `Money`. 위치는 `java/src/main/java/com/example/practice/domain/Money.java`다.
  - `public class Money`를 `public record Money(long amount)`로 바꾼다.
  - 음수 금액은 여전히 만들 수 없다. `plus`, `times`, `toString` 같은 1회 메서드는 그대로 둔다.
- 방향:
  - `record`는 '이 값을 담는 불변 객체'라고 선언만 하면 필드, 생성자, 접근자 `amount()`, `equals`, `hashCode`를 컴파일러가 만들어 주는 문법이다. 그래서 이번 일은 대부분 1회에 직접 쓴 코드 중 **record가 만들어 주는 것과 겹치는 부분을 지우는 일**이다.
  - 선언 줄만 바꾸고 컴파일하면 직접 선언한 필드에서 `field declaration must be static` 에러가 난다. record의 필드는 선언 줄의 괄호(`long amount`)로만 만들기 때문이다. 그 필드 줄을 지운다.
  - 필드를 지우면 컴파일은 되지만, 생성자와 `amount()` 메서드도 record가 만들어 주는 것과 같은 일을 한다. 생성자는 음수 검사만 남긴 compact constructor(매개변수 괄호 없이 쓰는 짧은 생성자)로 줄이고, `amount()`는 지운다.
  - 직접 정의한 `toString()`은 그대로 둔다. 있으면 record가 만드는 `Money[amount=1000]` 모양 대신 그것이 쓰인다.
- 확인: `./gradlew :java:test --tests '*Money*'`를 돌리면 `MoneyEqualityTest` 5개와 1회 `MoneyTest`가 모두 통과한다. `MoneyTest`는 고치지 않는다.

<details><summary>힌트 1: 무엇을 찾아보면 될까?</summary>

- 검색어: `자바 record`, `record compact constructor`
- 공식 튜토리얼: [dev.java](https://dev.java)의 'Using Record to Model Immutable Data'에서 compact constructor 부분
- record의 필드는 저절로 `private final`이라서 record 안에서는 필드 값을 바꿀 수 없다. 1회처럼 계산 결과는 새 `Money`로 돌려준다.
</details>
<details><summary>힌트 2: 의사코드로 보면?</summary>

```
record Money(amount)           ← 선언 줄의 괄호 안이 곧 필드
  compact 생성자 (매개변수 괄호 없이)
    amount가 0보다 작으면 IllegalArgumentException
    (this.amount = amount 줄은 쓰지 않는다. 블록이 끝나면 저절로 저장된다)
  plus, times, toString, plusVat, discountByPercent → 그대로
  amount() 메서드 → record가 만들어 주니 지운다
```
</details>

### 4. `Product` 만들기: 값과 검사
- 만들 것: 상품 클래스. 위치는 `java/src/main/java/com/example/practice/domain/Product.java`다.
  - `record`가 아닌 일반 클래스다. `new Product(id, 이름, 가격)`으로 만들고 `getId()`, `getName()`, `getPrice()`로 꺼낸다. id는 `long`, 이름은 `String`, 가격은 `Money`다.
  - 한 번 만든 상품의 값은 바꿀 수 없다. 값을 바꾸는 메서드(setter)를 만들지 않는다.
  - 다음 값이면 만들 수 없고 `IllegalArgumentException`을 던진다.
    - id가 0 이하
    - 이름이 `null`이거나 비어 있거나 공백뿐
    - 이름이 100자를 넘음 (100자까지는 된다)
    - 가격이 `null`
- 방향:
  - 1회 `Money`와 같은 모양이다. 필드는 `private final`로 두고, 생성자에서 **검사를 모두 먼저 한 뒤** 필드에 넣는다. 검사에 걸리면 예외가 나서 객체가 아예 만들어지지 않는다.
  - 이름 검사는 순서가 중요하다. `null`에서 메서드를 부르면 `NullPointerException`이 나니 `null`인지 먼저 본다.
  - 왜 `record`가 아닐까: 5번에서 같은 상품을 id로만 판단해야 하는데, record의 `equals`는 모든 필드를 비교한다.
- 확인: `./gradlew :java:test --tests '*ProductTest'`에서 위쪽 6개(`상품을_만들면_id와_이름과_가격을_돌려준다`부터 `가격이_없으면_상품을_만들_수_없다`까지)가 통과한다. 같은 상품을 판단하는 아래쪽 테스트 중 3개는 아직 실패하고, 5번에서 통과시킨다.

<details><summary>힌트 1: 무엇을 찾아보면 될까?</summary>

- `String`의 [`isBlank()`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/String.html#isBlank()): 비어 있거나 공백만 있으면 `true`다. `isEmpty()`는 길이가 0일 때만 `true`라서 `"   "`를 잡지 못한다.
- `String`의 `length()`: 글자 수를 돌려준다.
- `||`(또는): 왼쪽이 `true`면 오른쪽은 실행하지 않는다. 그래서 `null` 검사를 왼쪽에 두면 오른쪽에서 안심하고 메서드를 부를 수 있다.
- 1회 `Money` 생성자에서 음수를 막은 방식을 다시 본다.
</details>
<details><summary>힌트 2: 의사코드로 보면?</summary>

```
클래스 Product
  필드 id, name, price — 모두 private final
  생성자(id, name, price)
    id가 1보다 작으면 IllegalArgumentException
    name이 null이거나 공백뿐이면 IllegalArgumentException
    name 길이가 100보다 크면 IllegalArgumentException
    price가 null이면 IllegalArgumentException
    세 필드에 저장
  getId(), getName(), getPrice() → 필드 값을 돌려준다
```
</details>

### 5. `Product` 만들기: 같은 상품 판단
- 만들 것:
  - id가 같으면 이름과 가격이 달라도 같은 상품이다(`equals`가 `true`). id가 다르면 다른 상품이다.
  - 같은 상품이면 `hashCode`도 같다. 그래서 `HashSet`에 같은 상품을 여러 번 넣어도 하나만 남는다.
  - `null`이나 다른 타입의 값과 비교하면 예외 없이 `false`다.
- 방향:
  - `equals`와 `hashCode`는 모든 클래스가 `Object`에게서 물려받는 메서드다. 1회 `toString()`처럼 같은 모양으로 다시 정의하고 `@Override`를 붙인다.
  - 같음의 기준은 id **하나뿐**이다. `equals`와 `hashCode`가 같은 기준을 써야 한다.
  - 왜 둘을 맞춰야 하나: `HashSet`은 먼저 `hashCode`로 넣을 칸을 고르고, 같은 칸 안에서만 `equals`로 비교한다. 기준이 어긋나면 `equals`로는 같은데 다른 칸에 들어가서 두 번 저장된다.
- 확인: `./gradlew :java:test --tests '*ProductTest'`에서 11개가 모두 통과한다.

<details><summary>힌트 1: 무엇을 찾아보면 될까?</summary>

- [`Object.equals`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Object.html#equals(java.lang.Object))와 [`Object.hashCode`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Object.html#hashCode()) 설명: '`equals`로 같은 두 객체는 `hashCode`도 같아야 한다'는 약속이 적혀 있다.
- 검색어: `자바 instanceof 패턴 매칭`. `o instanceof Product other`는 'o가 Product면 other라는 이름으로 꺼내 쓴다'는 뜻이다. 타입 확인과 형 변환을 한 번에 하고, o가 `null`이면 `false`라서 `null`도 같이 걸러진다.
- `Long.hashCode(long 값)`: `long` 하나로 해시 코드를 만든다. 값이 여러 개면 `Objects.hash(...)`를 쓴다.
</details>
<details><summary>힌트 2: 의사코드로 보면?</summary>

```
@Override equals(Object o)     ← 매개변수 타입은 Product가 아니라 Object
  o가 Product가 아니면 false (null도 여기서 걸러짐)
  id가 같은지 돌려준다

@Override hashCode()
  id만으로 계산한 값을 돌려준다
```
- `equals(Product other)`처럼 매개변수 타입을 바꾸면 다시 정의한 것이 아니라 이름만 같은 새 메서드가 된다. `HashSet`과 `assertEquals`는 `equals(Object)`를 부르니 테스트가 실패한다. `@Override`를 붙여 두면 컴파일러가 이 실수를 잡아 준다.
</details>

### 6. `OrderStatus` 만들기
- 만들 것: 아래 표대로 바뀌는 주문 상태 enum. 위치는 `java/src/main/java/com/example/practice/domain/OrderStatus.java`다.
  - `getDescription()`: 표의 '이름'을 돌려준다.
  - `canChangeTo(다음 상태)`: 표에 있는 변경이면 `true`, 없으면 `false`. 같은 상태로 바꾸는 것도 표에 없으니 `false`다.
  - `changeTo(다음 상태)`: 바꿀 수 있으면 다음 상태를 돌려주고, 아니면 `IllegalStateException`을 던진다.

| 상수 | 이름 | 바꿀 수 있는 다음 상태 |
|---|---|---|
| `CREATED` | 주문 접수 | `PAID`, `CANCELED` |
| `PAID` | 결제 완료 | `SHIPPING`, `CANCELED` |
| `SHIPPING` | 배송 중 | `DELIVERED` |
| `DELIVERED` | 배송 완료 | 없음 |
| `CANCELED` | 주문 취소 | 없음 |

- 방향:
  - 세 조각으로 나눠 하나씩 한다. ① 상수마다 이름 붙이기 ② 표를 `canChangeTo`로 옮기기 ③ `changeTo`.
  - ① enum 상수도 객체라서 필드와 생성자를 가질 수 있다. 상수 뒤 괄호에 값을 쓰면 그 값이 enum의 생성자로 넘어간다.
  - ② 갈 수 있는 상태는 '지금 상태가 무엇이냐'에 따라 다르다. 그러니 지금 상태(`this`)로 경우를 나누고, 표의 한 줄을 한 경우로 옮긴다.
  - ③ `changeTo`는 표를 다시 쓰지 말고 `canChangeTo`에 물어본다. 규칙이 한 곳에만 있어야 나중에 규칙을 바꿀 때 한 곳만 고친다.
  - 예외 종류: 들어온 값(다음 상태)은 멀쩡하고 지금 상태에서 할 수 없는 일이라서, `IllegalArgumentException`이 아니라 `IllegalStateException`이다.
- 확인: `./gradlew :java:test --tests '*OrderStatusTest'`. ①을 마치면 `상태마다_화면에_보여_줄_이름이_있다`가 먼저 통과하고, ②와 ③까지 마치면 9개가 모두 통과한다. 실패하면 메시지에 `SHIPPING → CANCELED`처럼 어느 변경에서 틀렸는지 나온다.

<details><summary>힌트 1: 무엇을 찾아보면 될까?</summary>

- 검색어: `자바 enum 생성자 필드`. 공식 튜토리얼: [dev.java](https://dev.java)의 'Enums'
- `switch` 식: `case PAID -> 값`처럼 화살표로 쓰고 결과를 돌려줄 수 있다. 상수 여러 개는 `case DELIVERED, CANCELED -> 값`처럼 한 줄에 쓴다. enum의 상수를 모두 다루면 `default`가 없어도 된다. (검색어: `자바 switch 식 화살표`)
- 다른 방법: `Set.of(...)`나 `EnumSet.of(...)`로 갈 수 있는 상태 묶음을 만들고 `contains(next)`로 확인한다.
- enum 상수끼리는 `==`로 비교해도 된다. 상수마다 객체가 딱 하나라서 `equals`와 결과가 같다.
- 주의: 상수 선언 괄호 안에서 아래쪽 상수를 쓰면(`CREATED("주문 접수", PAID)`) `illegal forward reference` 컴파일 에러가 난다. 아직 만들어지지 않은 상수라서다. 그래서 갈 수 있는 상태는 메서드 안에서 고르는 쪽이 쉽다.
</details>
<details><summary>힌트 2: 의사코드로 보면?</summary>

```
enum OrderStatus
  CREATED("주문 접수"), PAID("결제 완료"), ...   ← 상수마다 이름을 괄호로 넘긴다
  필드 description (private final)
  생성자(description) → 필드에 저장 (enum 생성자는 저절로 private)
  getDescription() → description

  canChangeTo(next)
    지금 상태(this)가
      CREATED면    next가 PAID 또는 CANCELED인지 돌려준다
      PAID면       next가 SHIPPING 또는 CANCELED인지 돌려준다
      SHIPPING이면 next가 DELIVERED인지 돌려준다
      DELIVERED나 CANCELED면 false

  changeTo(next)
    canChangeTo(next)가 false면 IllegalStateException
    next를 돌려준다
```
</details>

### 7. 직접 만든 테스트 추가하기
- 만들 것: 내가 정한 조건 하나 이상을 확인하는 테스트. 새 테스트 파일을 만들거나 2회 테스트 파일 맨 아래에 추가한다.
- 방향:
  - 테스트 이름에는 조건과 기대하는 결과를 같이 쓴다(예: `가격이_0원인_상품도_만들_수_있다`). 테스트가 실패하면 Gradle 출력에는 주석 없이 이름만 나온다.
  - 고르기 어려우면 아래 중 하나를 쓴다.
    - 주문이 접수부터 배송 완료까지 `changeTo`를 이어서 불러 진행되는 흐름
    - 0원 상품을 허용할지 정하고 테스트로 표현하기
    - 1회 리뷰에서 남은 할인율 경계값: 0%와 100%는 되고, -1%와 101%는 예외
- 확인: 무언가를 막는 테스트를 썼다면, 그 검사를 잠깐 지우거나 조건을 바꿔(예: `>`를 `>=`로) 테스트가 **실패하는지** 보고 되돌린다. 지워도 통과하면 그 테스트는 검사를 지키지 못하고 있다.

<details><summary>힌트 1: 어디서부터 쓸까?</summary>

- 주어진 테스트 중 비슷한 것을 하나 복사해서 이름과 값을 바꾸는 것부터 시작한다. 메서드 위의 `@Test`를 빠뜨리면 실행되지 않는다.
- 준비 → 실행 → 확인 세 덩어리로 쓰고, 사이에 빈 줄을 둔다.
- 흐름 테스트라면 `changeTo`가 다음 상태를 돌려주니 `.changeTo(...).changeTo(...)`처럼 이어 부를 수 있다. 1회 `Money`의 `plus`를 이어 부르는 것과 같다.
</details>

### 8. PR 열기
- 만들 것: `task` → `main` PR
- 방향:
  - 할 일 하나를 끝낼 때마다 커밋하면 메시지 쓰기가 쉽다. 메시지에는 무엇을 바꿨는지 쓴다(예: `[2회] Money를 record로 변경`, `[2회] 주문 상태 변경 규칙 추가`). `[2회] 수정`처럼 순서만 있으면 나중에 `git log`에서 찾기 어렵다.
  - 올리기 전에 새로 만든 변수와 매개변수 이름을 훑어본다. 타입(`bigDecimal…`)이나 계산 방법(`down…`)이 아니라 그 값이 무엇인지를 말하는 이름이어야 한다.
- 확인: push하기 전에 `./gradlew test`가 `BUILD SUCCESSFUL`로 끝난다. PR을 열면 리뷰 루틴이 테스트를 돌리고 리뷰를 남긴다.

## 완료 기준
- [ ] `./gradlew test` 통과 (1회 테스트와 2회 테스트 `MoneyEqualityTest` 5개, `ProductTest` 11개, `OrderStatusTest` 9개 포함)
- [ ] `Money`를 `record`로 바꾸기
- [ ] 직접 만든 테스트 1개 이상 추가
- [ ] `task` 브랜치에서 PR 열기 (리뷰를 보고 머지하면 완료)

## 면접 포인트
- 불변 객체를 쓰면 무엇이 좋은가? (`Money` 하나를 여러 주문이 같이 써도 안전한 이유)
- 상태 변경 규칙을 서비스 코드의 `if`가 아니라 도메인 객체(`OrderStatus`) 안에 두면 무엇이 좋은가?
- `equals`를 다시 정의할 때 `hashCode`도 같이 정의해야 하는 이유는 무엇인가?
- 값 객체와 엔티티는 같음을 어떻게 다르게 판단하는가? `record`는 어느 쪽에 어울리는가?

## 더 해보기 (선택)
- 1회 리뷰에서 남은 점 정리하기: `vat는_별도입니다_고객님`의 이름에 기대하는 결과 쓰기, 원 미만을 버리는 계산을 `private` 메서드 하나로 모으기. 이제 `Money`끼리 비교할 수 있으니, 직접 만든 1회 테스트에서 `.amount()`를 꺼내 비교하던 곳을 `Money` 비교로 바꿔 봐도 된다.
- `IllegalStateException` 메시지에 지금 상태와 바꾸려던 상태를 넣기(예: "배송 중 상태에서는 주문 취소로 바꿀 수 없습니다."). `assertThrows`가 돌려주는 예외로 메시지까지 확인하는 테스트를 써 본다.
- 상품 가격 바꾸기: `Product`를 불변으로 두면서 가격만 바뀐 새 `Product`를 돌려주는 메서드를 만들고, 바꾼 뒤에도 같은 상품(`equals`)인지 테스트로 확인하기.
