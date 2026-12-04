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

