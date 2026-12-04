# 2회. 상품과 주문 상태
> 단계: 1단계 Java 기초 · 예상 시간: 1시간 30분~2시간

## 오늘의 목표
`Money`를 `record`로 바꿔 금액이 같으면 같은 값으로 보게 하고, id로 구분하는 상품 `Product`와 정해진 순서로만 바뀌는 주문 상태 `OrderStatus`를 만든다.

## 배울 것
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
1. 시작 준비
   - `task` 브랜치를 `main`에 맞춘다. 1회 PR은 rebase 방식으로 머지되어, `main`에는 같은 내용의 커밋이 다른 해시로 들어갔다. 지금 `task`에 `main`을 merge하면 다음 PR에 1회 커밋이 다시 보이고 rebase 머지가 막힐 수 있다. 1회 내용은 모두 `main`에 들어갔고 `task`에는 아직 새 작업이 없으니, `task`를 `main`에서 다시 만든다.
     ```
     git switch main
     git pull
     git switch -C task
     git push --force-with-lease -u origin task
     ```
     `git switch -C task`는 `task`를 지금 위치(`main`)로 다시 만든다. `--force-with-lease`는 원격의 `task`가 내가 마지막으로 받아 본 상태일 때만 덮어써서, 모르는 커밋을 지우지 않는다. 앞으로도 PR을 rebase나 squash로 머지했다면 다음 회차를 이 순서로 시작한다.
   - `./gradlew test`를 돌려 본다. 처음에는 `Product`와 `OrderStatus`가 없어서 **컴파일 에러(`cannot find symbol`)가 나는 것이 정상**이다.
   - 컴파일 에러가 하나라도 있으면 테스트가 하나도 실행되지 않는다. 그래서 먼저 테스트가 부르는 클래스, 상수, 메서드를 껍데기로 만들어 컴파일부터 되게 한다(메서드는 아무 값이나 돌려줘도 된다). 그러면 컴파일 에러가 테스트 실패로 바뀌고, 하나씩 채우면서 통과시킬 수 있다.
   - 한 파일만 돌리기: `./gradlew :java:test --tests '*OrderStatusTest'`

2. `Money`를 `record`로 바꾸기
   - 위치: `java/src/main/java/com/example/practice/domain/Money.java`
   - `public class Money`를 `public record Money(long amount)`로 바꾼다. `record`가 만들어 주는 것(필드, 생성자, `amount()`)과 겹치는 코드는 지운다.
   - 음수 금액 검사는 compact constructor로 옮긴다. `plus`, `times`, `toString` 같은 1회 메서드는 그대로 둔다. 직접 정의한 `toString()`이 있으면 `record`가 만드는 `Money[amount=1000]` 모양 대신 그것이 쓰인다.
   - 1회 테스트(`MoneyTest`)는 고치지 않고 그대로 통과해야 한다. 여기에 더해 금액이 같으면 같은 `Money`가 된다.

   테스트 코드: `java/src/test/java/com/example/practice/domain/MoneyEqualityTest.java`

3. 상품 `Product` 만들기
   - 위치: `java/src/main/java/com/example/practice/domain/Product.java`
   - `record`가 아닌 일반 클래스로 만든다. `record`의 `equals`는 모든 필드를 비교해서, 가격이 바뀐 같은 상품을 다른 상품으로 보기 때문이다.
   - `new Product(id, 이름, 가격)`으로 만들고 `getId()`, `getName()`, `getPrice()`로 꺼낸다. id는 `long`, 이름은 `String`, 가격은 `Money`다.
   - 한 번 만든 상품의 값은 바꿀 수 없다.
   - 다음 값으로는 만들 수 없다. 모두 `IllegalArgumentException`을 던진다.
     - id가 0 이하
     - 이름이 `null`이거나 비어 있거나 공백뿐
     - 이름이 100자를 넘음 (100자까지는 된다)
     - 가격이 `null`
   - id가 같으면 이름과 가격이 달라도 같은 상품이다(`equals`). `hashCode`도 같은 기준을 따른다. `null`이나 다른 타입과 비교하면 예외 없이 `false`다.

   테스트 코드: `java/src/test/java/com/example/practice/domain/ProductTest.java`

4. 주문 상태 `OrderStatus` 만들기
   - 위치: `java/src/main/java/com/example/practice/domain/OrderStatus.java`
   - 상태와 화면에 보여 줄 이름(`getDescription()`), 바꿀 수 있는 다음 상태

     | 상수 | 이름 | 바꿀 수 있는 다음 상태 |
     |---|---|---|
     | `CREATED` | 주문 접수 | `PAID`, `CANCELED` |
     | `PAID` | 결제 완료 | `SHIPPING`, `CANCELED` |
     | `SHIPPING` | 배송 중 | `DELIVERED` |
     | `DELIVERED` | 배송 완료 | 없음 |
     | `CANCELED` | 주문 취소 | 없음 |

   - `canChangeTo(다음 상태)`: 표에 있으면 `true`, 없으면 `false`를 돌려준다. 같은 상태로 바꾸는 것도 표에 없으니 `false`다.
   - `changeTo(다음 상태)`: 바꿀 수 있으면 다음 상태를 돌려주고, 아니면 `IllegalStateException`을 던진다. enum 상수는 불변이라 자기 자신을 바꾸지 않고, `Money`의 `plus`처럼 결과를 돌려준다.

   테스트 코드: `java/src/test/java/com/example/practice/domain/OrderStatusTest.java`

5. 직접 만든 테스트 1개 이상 추가하기
   - 새 테스트 파일을 만들거나 2회 테스트 파일 맨 아래에 추가한다.
   - 테스트 이름에는 조건과 기대하는 결과를 같이 쓴다(예: `가격이_0원인_상품도_만들_수_있다`). 테스트가 실패하면 Gradle 출력에는 주석 없이 이름만 나온다.
   - 무언가를 막는 테스트를 썼다면, 그 검사를 잠깐 지우거나 조건을 바꿔(예: `>`를 `>=`로) 테스트가 실패하는지 확인하고 되돌린다. 지워도 통과하면 그 테스트는 검사를 지키지 못하고 있다.
   - 예시
     - 주문이 접수부터 배송 완료까지 `changeTo`를 이어서 불러 진행되는 흐름
     - 0원 상품을 허용할지 정하고 테스트로 표현하기
     - 1회 리뷰에서 남은 할인율 경계값: 0%와 100%는 되고, -1%와 101%는 예외

6. PR 열기
   - push하기 전에 `./gradlew test`로 모두 통과하는지 본다.
   - 커밋 메시지에는 무엇을 바꿨는지 쓴다(예: `[2회] Money를 record로 변경`, `[2회] 주문 상태 변경 규칙 추가`). `[2회] 수정`처럼 순서만 있으면 나중에 `git log`에서 찾기 어렵다.
   - 올리기 전에 새로 만든 변수와 매개변수 이름을 훑어본다. 타입(`bigDecimal…`)이나 계산 방법(`down…`)이 아니라 그 값이 무엇인지를 말하는 이름이어야 한다.
   - `task` 브랜치에서 `main`으로 PR을 연다.

## 완료 기준
- [ ] `./gradlew test` 통과 (1회 테스트와 2회 테스트 `MoneyEqualityTest` 5개, `ProductTest` 11개, `OrderStatusTest` 9개 포함)
- [ ] `Money`를 `record`로 바꾸기
- [ ] 직접 만든 테스트 1개 이상 추가
- [ ] `task` 브랜치에서 PR 열기 (리뷰를 보고 머지하면 완료)

## 힌트 (막힐 때 하나씩 펼치기)
<details><summary>힌트 1: 무엇을 어디에 두면 될까?</summary>

- `Money`: 클래스를 `record`로 바꾸면 필드, 생성자, `amount()`, `equals`, `hashCode`는 `record`가 만든다. 직접 쓴 코드 중 이것들과 겹치는 것을 지우고 음수 검사만 남긴다.
- `Product`: 1회 `Money`처럼 검사는 생성자 한 곳에 모으고, 필드는 바꿀 수 없게 만든다. 같은지 판단하는 기준은 id 하나뿐이다. `equals`와 `hashCode`가 같은 기준을 써야 한다. 기준이 다르면 `equals`로는 같은데 `HashSet`에는 두 번 들어가는 일이 생긴다.
- `OrderStatus`: '지금 상태 → 바꿀 수 있는 상태들' 표를 enum 안에 둔다. 상태를 쓰는 쪽(3회에 만들 주문, 나중의 서비스)은 규칙을 몰라도 `canChangeTo`나 `changeTo`만 부르면 된다. `changeTo`는 표를 다시 쓰지 말고 `canChangeTo`에 물어보면 규칙이 한 곳에만 남는다. 1회 리뷰에서 '원 미만 버림'이 두 메서드에 따로 들어 있던 것과 같은 이야기다.
</details>

<details><summary>힌트 2: 어떤 문법과 API를 쓰면 될까?</summary>

- compact constructor: `public Money { ... }`처럼 괄호와 매개변수 없이 쓴다. 안에서 `amount`는 매개변수이고, 블록이 끝나면 필드에 저절로 저장된다.
- `equals(Object o)`: `instanceof` 패턴(`o instanceof Product other`)을 쓰면 타입 확인과 형 변환을 한 번에 한다. `null instanceof 타입`은 항상 `false`라서 `null`도 함께 걸러진다.
- `hashCode()`: `Long.hashCode(long)`이나 `Objects.hash(...)`. 넘기는 값이 `equals`의 기준과 같아야 한다.
- 문자열 검사: `isBlank()`(비어 있거나 공백뿐이면 `true`), `length()`. `null`에서 메서드를 부르면 `NullPointerException`이 나니 검사 순서를 생각한다.
- enum 필드: 상수 뒤 괄호에 값을 쓰면(`CREATED("주문 접수")`) enum 생성자로 넘어간다. enum 생성자는 저절로 `private`이다.
- 바꿀 수 있는 상태 고르기: `switch` 식(`case PAID -> ...`), 또는 `Set.of(...)`나 `EnumSet.of(...)`와 `contains`.
- 주의: 상수 선언의 괄호 안에서 아래쪽에 선언된 상수를 쓰면(`CREATED("주문 접수", PAID)`) `illegal forward reference` 컴파일 에러가 난다. 아직 만들어지지 않은 상수라서다. 그래서 다음 상태 목록은 메서드 안에서 고르는 쪽이 쉽다.
</details>

<details><summary>힌트 3: 의사코드로 보면?</summary>

```
record Money(amount)
  compact 생성자: amount가 0보다 작으면 IllegalArgumentException
  (plus, times, toString 같은 1회 메서드는 그대로)

클래스 Product
  필드 id, name, price: 모두 한 번 정하면 못 바꿈
  생성자(id, name, price)
    id가 1보다 작으면 IllegalArgumentException
    name이 null이거나 공백뿐이면 IllegalArgumentException
    name이 100자보다 길면 IllegalArgumentException
    price가 null이면 IllegalArgumentException
  getId(), getName(), getPrice()
  equals(o)
    o가 Product가 아니면 false (null도 여기서 걸러짐)
    id가 같은지 돌려준다
  hashCode() → id로만 계산

enum OrderStatus
  CREATED("주문 접수"), PAID("결제 완료"), ...
  필드 description, getDescription()
  canChangeTo(next)
    지금 상태(this)에 따라 바꿀 수 있는 상태 목록을 고른다
    next가 그 목록에 있는지 돌려준다
  changeTo(next)
    canChangeTo(next)가 false면 IllegalStateException
    next를 돌려준다
```
</details>

## 면접 포인트
- 불변 객체를 쓰면 무엇이 좋은가? (`Money` 하나를 여러 주문이 같이 써도 안전한 이유)
- 상태 변경 규칙을 서비스 코드의 `if`가 아니라 도메인 객체(`OrderStatus`) 안에 두면 무엇이 좋은가?
- `equals`를 다시 정의할 때 `hashCode`도 같이 정의해야 하는 이유는 무엇인가?
- 값 객체와 엔티티는 같음을 어떻게 다르게 판단하는가? `record`는 어느 쪽에 어울리는가?

## 더 해보기 (선택)
- 1회 리뷰에서 남은 점 정리하기: `vat는_별도입니다_고객님`의 이름에 기대하는 결과 쓰기, 원 미만을 버리는 계산을 `private` 메서드 하나로 모으기. 이제 `Money`끼리 비교할 수 있으니, 직접 만든 1회 테스트에서 `.amount()`를 꺼내 비교하던 곳을 `Money` 비교로 바꿔 봐도 된다.
- `IllegalStateException` 메시지에 지금 상태와 바꾸려던 상태를 넣기(예: "배송 중 상태에서는 주문 취소로 바꿀 수 없습니다."). `assertThrows`가 돌려주는 예외로 메시지까지 확인하는 테스트를 써 본다.
- 상품 가격 바꾸기: `Product`를 불변으로 두면서 가격만 바뀐 새 `Product`를 돌려주는 메서드를 만들고, 바꾼 뒤에도 같은 상품(`equals`)인지 테스트로 확인하기.
