# Лаборатори №12: Загварт суурилсан тест ба мини model checker

F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

- **Овог нэр:** О.Мэнд-Амар
- **Оюутны код:** B232270001

### Орчин (`java -version`, `mvn -version` командын гаралт)

```
$ java -version
openjdk version "17.0.19" 2026-04-21
OpenJDK Runtime Environment Homebrew (build 17.0.19+0)
OpenJDK 64-Bit Server VM Homebrew (build 17.0.19+0, mixed mode, sharing)

$ mvn -version
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Maven home: /opt/homebrew/Cellar/maven/3.9.16/libexec
Java version: 26.0.1, vendor: Homebrew, runtime: /opt/homebrew/Cellar/openjdk/26.0.1/libexec/openjdk.jdk/Contents/Home
Default locale: en_MN, platform encoding: UTF-8
OS name: "mac os x", version: "27.2.1", arch: "aarch64", family: "mac"
```

### Төслийн бүтэц

```
lab12-fsm/
├── .gitignore
├── pom.xml
├── README.md
├── fsm.mmd                       # Хэсэг A-гийн FSM диаграм (тусдаа Mermaid файл)
├── results/                      # бүх ажиллуулалтын бүтэн текст гаралт (tee)
│   ├── mvn-test-B.txt
│   ├── checker-bug.txt
│   ├── mvn-test-regression-red.txt
│   ├── checker-clean.txt
│   └── mvn-test-final.txt
└── src/
    ├── main/java/mn/edu/must/sqat/GumballMachine.java
    └── test/java/mn/edu/must/sqat/
        ├── GumballMachineTest.java   # Хэсэг B (+ D-гийн регресс тест)
        └── ExplorerTest.java         # Хэсэг C: bounded model checker
```

---

## Хэсэг A: FSM (Mermaid stateDiagram)

Диаграм нь кодын толгой дахь **спецификацийг** (машин юу хийх ЁСТОЙ) дүрсэлнэ. Шошго нь лекцийн `event [guard] / activity (буцаах утга)` хэлбэртэй. Нийт **13 шилжилт** (IDLE 4, READY 5, SOLD_OUT 4) + **эхлэлийн 2**; READY + turnCrank нь guard-аараа хоёр өөр шилжилт (T7, T8) болно. Үл тоомсорлогдох шилжилтүүд нь өөр рүүгээ буцах нум (self-loop) байдлаар орсон.

Ижил диаграм тусдаа [`fsm.mmd`](fsm.mmd) файлд байгаа (VS Code-ийн Mermaid extension-ээр preview хийнэ). README доторх блок ба `fsm.mmd` нь агуулгаараа ижил.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]
    IDLE --> READY : T1 insertCoin / hasCoin=true (true)
    IDLE --> IDLE : T2 ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : T3 turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : T4 refill(n) [n > 0] / gumballs+=n (true)
    READY --> READY : T5 insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : T6 ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : T7 turnCrank [gumballs > 1] / бохь гаргана, hasCoin=false (true)
    READY --> SOLD_OUT : T8 turnCrank [gumballs == 1] / бохь гаргана, hasCoin=false (true)
    READY --> READY : T9 refill(n) [n > 0] / gumballs+=n (true)
    SOLD_OUT --> SOLD_OUT : T10 insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : T11 ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : T12 turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : T13 refill(n) [n > 0] / gumballs+=n (true)
    note right of SOLD_OUT
        refill(n) [n ≤ 0] дурын төлөвт өөрчлөлтгүй (false)
    end note
```

Инвариантууд (ямар ч үед үнэн байх ёстой):

| ID | Инвариант |
|----|-----------|
| I1 | `gumballs >= 0` |
| I2 | `state == SOLD_OUT  <=>  gumballs == 0` |
| I3 | `hasCoin == true    <=>  state == READY` |


---

## Хэсэг B: Шилжилтийн 100% хамралттай тестүүд

Файл: `src/test/java/mn/edu/must/sqat/GumballMachineTest.java`. Шилжилт бүрд нэг тусдаа тест; тест бүр (1) тухайн эх төлөвт хүргэх богино бэлтгэл (`idle(n)`, `ready(n)`, `soldOut()` туслахууд), (2) event-ийн дуудалт, (3) очих төлөв, буцаах утга, `gumballs` ба `dispensed`-ийн assert-аас бүрдэнэ.

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|----------|-------|-------|------------|-------------|
| S1 | [*] | `new GumballMachine(n)` | n > 0 | IDLE | `s1_init_positive_toIdle` |
| S2 | [*] | `new GumballMachine(n)` | n == 0 | SOLD_OUT | `s2_init_zero_toSoldOut` |
| T1 | IDLE | `insertCoin` | — | READY (true) | `t01_idle_insertCoin_toReady` |
| T2 | IDLE | `ejectCoin` | — | IDLE (false) | `t02_idle_ejectCoin_ignored` |
| T3 | IDLE | `turnCrank` | — | IDLE (false) | `t03_idle_turnCrank_ignored` |
| T4 | IDLE | `refill(n)` | n > 0 | IDLE (true) | `t04_idle_refill_staysIdle` |
| T5 | READY | `insertCoin` | — | READY (false) | `t05_ready_insertCoin_ignored` |
| T6 | READY | `ejectCoin` | — | IDLE (true) | `t06_ready_ejectCoin_toIdle` |
| T7 | READY | `turnCrank` | gumballs > 1 | IDLE (true) | `t07_ready_turnCrank_manyLeft_toIdle` |
| T8 | READY | `turnCrank` | gumballs == 1 | SOLD_OUT (true) | `t08_ready_turnCrank_lastOne_toSoldOut` |
| T9 | READY | `refill(n)` | n > 0 | READY (true) | `t09_ready_refill_staysReady` |
| T10 | SOLD_OUT | `insertCoin` | — | SOLD_OUT (false) | `t10_soldOut_insertCoin_rejected` |
| T11 | SOLD_OUT | `ejectCoin` | — | SOLD_OUT (false) | `t11_soldOut_ejectCoin_ignored` |
| T12 | SOLD_OUT | `turnCrank` | — | SOLD_OUT (false) | `t12_soldOut_turnCrank_ignored` |
| T13 | SOLD_OUT | `refill(n)` | n > 0 | IDLE (true) | `t13_soldOut_refill_toIdle` |
| R0 | дурын | `refill(n)` | n ≤ 0 | өөрчлөлтгүй (false) | `r0_refill_nonPositive_noChange` |

Шилжилтийн хамралт: 13/13 + эхлэлийн 2/2 = **100%** (нэмээд R0).

```
mvn clean test 2>&1 | tee results/mvn-test-B.txt
```

`results/mvn-test-B.txt`-ийн дүн: **Tests run: 16, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS**. Бүх тест ногоон, алдаа энэ шатанд «харагдсангүй».

**Юу батлав / юу батлаж чадахгүй вэ.** Ногоон 16 тест нь спецификацийн шилжилт бүр нэг төлөөлөх эх төлөвөөс (жишээ нь READY-д 3 эсвэл 1 бохьтой) зөв очих төлөв, буцаах утга, `gumballs`/`dispensed`-ийг өгч байгааг баталж байна. Харин эдгээр нь (1) зөвхөн assert хийсэн талбаруудыг шалгадаг — `hasCoin`-ийг аль ч тестэд шалгаагүй; (2) шилжилт бүрийг ганц удаа, тусад нь шалгадаг тул шилжилтүүдийн ДАРААЛЛААС үүсэх төлөвийг шалгахгүй; (3) I1–I3 инвариант хүрч болох БҮХ төлөвт үнэн гэдгийг огт баталдаггүй. Шилжилтийн 100% хамралт нь «шилжилт бүрийг нэг удаа гүйлгэсэн» гэсэн үг болохоос «алдаагүй» гэсэн үг биш.


---

## Хэсэг C: Мини bounded model checker

Файл: `src/test/java/mn/edu/must/sqat/ExplorerTest.java` (JUnit тест). Events = `[insertCoin, ejectCoin, turnCrank, refill(2)]`, эхний бохь ∈ {0, 1, 3}. Гүнийг 0, 1, …, 5 гэж **өсгөж** (iterative deepening) хайдаг: гүн бүрд 4^гүн дарааллыг 4-тын тооллын код болгон тоочиж, шинэ машин дээр гүйцэтгээд I1–I3-ийг шалгана. Зөрчил олдсон ч хайлт зогсохгүй; хамгийн эхний зөрчил (= хамгийн богино) хадгалагдана. Төгсгөлд `assertEquals(4095, executions)` ба `assertEquals(0, violations)` — зөрчил байвал тест УНАНА.

Шалгах тоо: (4⁰ + 4¹ + … + 4⁵) × 3 = 1365 × 3 = **4095 гүйцэтгэл** (хоосон дарааллыг тооцохгүй бол 4092).

```
mvn test -Dtest=ExplorerTest 2>&1 | tee results/checker-bug.txt
```

`results/checker-bug.txt`-ийн гаралт (**BUILD FAILURE**, Tests run: 1, Failures: 1):

| Гүн | Дараалал × эхлэл | Гүйцэтгэл | Зөрчилтэй |
|-----|------------------|-----------|-----------|
| 0 | 1 × 3 | 3 | 0 |
| 1 | 4 × 3 | 12 | 0 |
| 2 | 16 × 3 | 48 | 1 |
| 3 | 64 × 3 | 192 | 7 |
| 4 | 256 × 3 | 768 | 35 |
| 5 | 1024 × 3 | 3072 | 153 |
| **Нийт** | | **4095** (хоосон бус 4092) | **196** |

**Хамгийн богино сөрөг жишээ (урт 2):**

```
эхний бохь = 1,  дараалал = [insertCoin, turnCrank]
зөрчсөн: I3 (hasCoin <=> READY)
төгсгөлийн төлөв: state=SOLD_OUT, hasCoin=true, gumballs=0
```

Сүүлийн бохийг зарахад машин SOLD_OUT болсон ч `hasCoin` нь `true` хэвээр үлдэж байна — зоос «зарцуулагдаагүй».

**Хэсэг B яагаад алдсан бэ.** Энэ дараалал яг T8 тест (`t08_ready_turnCrank_lastOne_toSoldOut`)-ийн бэлтгэл ба event-тэй ижил: `new(1) → insertCoin → turnCrank`. Тест нь очих төлөв (SOLD_OUT), буцаах утга (true), `gumballs == 0`, `dispensed == 1`-ийг шалгасан — бүгд зөв тул ногоон гарсан. Алдаа зөвхөн assert хийгээгүй `hasCoin` талбарт байгаа учир тест шилжилтийг «гүйлгэсэн» ч алдааг «хараагүй». Цаашлаад энэ алдаа нийтийн буцаах утгуудаар ажиглагдахгүй: жишээ нь `new(1) → insertCoin → turnCrank → refill(2)` дараа машин IDLE, `hasCoin=true` болох ч `insertCoin()` нь `state`-ийг л шалгадаг тул ердийнх шиг ажилладаг. Тиймээс шилжилтийн тест (гаралтыг шалгадаг) алдсан, харин инвариант шалгагч (бүх төлөвийн дотоод уялдааг шалгадаг) 4095-аас 196 зөрчилтэй дарааллыг олсон.


---

## Хэсэг D: Алдааг засах ба дахин баталгаажуулах

**Алдааны шинжилгээ.** Сөрөг жишээний дагуу `turnCrank()`-ийн `else` салбарт (бохь 0 болох үед) `hasCoin = false` мартагдсан: `hasCoin` талбар SOLD_OUT төлөвт «мартагдсан» байна. `if (gumballs > 0)` салбарт л зоосыг цэвэрлэж байсан.

**D1 — регресс тест (засварын өмнө УЛААН).** Сөрөг жишээг `GumballMachineTest`-д энгийн JUnit тест болгон нэмсэн:

```java
@Test
@DisplayName("REG: new(1) -> insertCoin -> turnCrank : SOLD_OUT болоход hasCoin=false байх (I3)")
void regression_lastGumball_mustClearCoin() {
    GumballMachine m = new GumballMachine(1);
    assertTrue(m.insertCoin());
    assertTrue(m.turnCrank());
    assertEquals(State.SOLD_OUT, m.getState());
    assertEquals(0, m.getGumballs());
    assertFalse(m.hasCoin(), "I3 зөрчигдлөө: SOLD_OUT төлөвт hasCoin=true үлдсэн");
}
```

```
mvn test -Dtest=GumballMachineTest 2>&1 | tee results/mvn-test-regression-red.txt
```

`results/mvn-test-regression-red.txt`: **Tests run: 17, Failures: 1** — унасан нь `regression_lastGumball_mustClearCoin` (BUILD FAILURE).


**D2 — засвар.** `src/main` зөвхөн энэ commit-д өөрчлөгдсөн (`git diff Starter HEAD -- src/main`):

```diff
@@ -60,8 +60,8 @@ public class GumballMachine {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;          // зоос аль ч салбарт зарцуулагдана (I3)
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

Регресс тест улаан → **ногоон**. Дахин баталгаажуулалт:

```
mvn test -Dtest=ExplorerTest 2>&1 | tee results/checker-clean.txt
mvn clean test 2>&1 | tee results/mvn-test-final.txt
```

- `results/checker-clean.txt`: нийт **4095** гүйцэтгэл (хоосон бус 4092), зөрчилтэй **0** — «гүн 5 хүртэл зөрчилгүй», BUILD SUCCESS.
- `results/mvn-test-final.txt`: **Tests run: 18, Failures: 0, Errors: 0, Skipped: 0** (16 шилжилтийн тест + 1 регресс + 1 checker), BUILD SUCCESS.

**«Гүн 5-д зөрчилгүй» = баталгаа мөн үү?** Үгүй. Энэ нь зөвхөн сонгосон хязгаар дотор — 5 хүртэлх урттай, 4 event (refill нь зөвхөн 2), эхний бохь {0, 1, 3} — бүх дарааллыг шалгасан гэсэн үг; 6+ алхам шаарддаг, өөр утгатай (жишээ нь `refill(Integer.MAX_VALUE)`-ийн int overflow I1-ийг зөрчих) эсвэл загварт ороогүй орчны (олон thread) алдааг илрүүлэхгүй. Энэ машины хувьд «жижиг хүрээний таамаглал» ёсоор ихэнх алдаа богино дараалалд илэрдэг тул итгэл нэлээд өндөр боловч математик нотолгоо биш.


---

## Дүгнэлт

Загвараас тест гаргах арга (Хэсэг A–B) нь спецификацийг нүдэнд харагдах FSM болгож, «ямар тест хангалттай вэ» гэдэгт тодорхой, хэмжигдэхүйц хариу өгсөн: 13 шилжилт + 2 эхлэл = 16 тест, шилжилтийн 100% хамралт. Гэвч энэ хамралт нь шилжилт бүрийг ганц төлөөлөх нөхцөлд, зөвхөн assert хийсэн гаралтаар шалгадаг тул T8-ийн тест алдаатай кодыг яг гүйлгэсэн хэрнээ ногоон гарсан. Инвариант шалгалт (Хэсэг C) нь асуултыг «энэ шилжилт зөв үү» биш «хүрч болох БҮХ төлөвт ямагт үнэн байх ёстой зүйл үнэн үү» болгон өөрчилж, 4095 гүйцэтгэлээс 196 зөрчлийг олж, хамгийн богино (2 алхамтай) сөрөг жишээг автоматаар гаргасан. Тэр сөрөг жишээ шууд регресс тест болж (D1), алдааг засах (D2) ба дахин баталгаажуулахад ашиглагдсан — хоёр арга бие биеэ нөхдөг: загвараас тест нь хурдан, ойлгомжтой, CI-д байнга ажиллах «зөв зан төлөвийн» жишээ өгдөг бол инвариант шалгагч хүний санаанд орохгүй дарааллыг системтэйгээр шалгадаг. Гэхдээ манай checker хязгаарлагдмал (гүн 5, гараар сонгосон утгууд, давхардсан төлөвүүдийг дахин дахин гүйцэтгэдэг), тиймээс «гүн 5-д зөрчилгүй» нь баталгаа биш. TLA+ (TLC model checker) шиг багаж энэ лабын Хэсэг C-г «том» болгодог: машиныг ба I1–I3-ийг албан ёсны спецификаци болгож, хүрч болох төлөвийн орон зайг давхардалгүй (state hashing) бүрэн хайж, тогтмол цэг хүртэл — өөрөөр хэлбэл гүний хязгааргүйгээр — шалгадаг. Түүнчлэн TLA+ нь safety инвариантаас гадна liveness («зоос оруулбал эцэст нь бохь эсвэл зоосоо авна») шиг цаг хугацааны шинж, олон процессын interleaving-ийг шалгаж, сөрөг жишээг алхам алхмаар автоматаар гаргадаг тул Хэсэг A-гийн гараар зурсан загварыг ч гүйцэтгэх боломжтой спецификаци болгодог.
