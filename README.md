# Lab 12 — Finite State Machine

**Оюутан:** C. Асилан  
**Оюутны код:** B232270115  
**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест

## Програм ажиллуулсан орчин

**Java:**
```text
openjdk version "21.0.13.1" 2026-11-17
OpenJDK Runtime Environment (build 21.0.13.1+2-1-24.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 21.0.13.1+2-1-24.04.1-Ubuntu, mixed mode, sharing)
```

**Maven:**
```text
Apache Maven 3.8.7
Maven home: /usr/share/maven
Java version: 21.0.13.1, vendor: Ubuntu
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "7.0.0-44-generic", arch: "amd64"
```

## Part A — FSM диаграм

```mermaid
stateDiagram-v2
    [*] --> IDLE: new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT: new GumballMachine(n) [n == 0]

    IDLE --> READY: insertCoin / hasCoin=true
    IDLE --> IDLE: ejectCoin / өөрчлөлтгүй (false)
    IDLE --> IDLE: turnCrank / өөрчлөлтгүй (false)
    IDLE --> IDLE: refill(n>0) / gumballs нэмэгдэнэ

    READY --> READY: insertCoin / өөрчлөлтгүй (false)
    READY --> IDLE: ejectCoin [hasCoin=true] / hasCoin=false
    READY --> IDLE: turnCrank [gumballs > 1] / gumballs--, dispensed++, hasCoin=false
    READY --> SOLD_OUT: turnCrank [gumballs == 1] / gumballs--, dispensed++, hasCoin=false
    READY --> READY: refill(n>0) / gumballs нэмэгдэнэ

    SOLD_OUT --> SOLD_OUT: insertCoin / өөрчлөлтгүй (false)
    SOLD_OUT --> SOLD_OUT: ejectCoin / өөрчлөлтгүй (false)
    SOLD_OUT --> SOLD_OUT: turnCrank / өөрчлөлтгүй (false)
    SOLD_OUT --> IDLE: refill(n>0) / gumballs нэмэгдэнэ
```

Энэхүү FSM нь IDLE, READY, SOLD_OUT гэсэн 3 төлөвтэй. Нийт 13 шилжилт болон 2 эхлэлийн нөхцөлтэй.

## Part B — Шилжилтийн тестүүд

Шилжилт бүрийг тусдаа JUnit тестээр шалгасан. Нийт 13 шилжилт болон 2 эхлэлийн нөхцөлийг хамруулсан. Мөн `refill(0)` болон сөрөг утгын нэмэлт тест оруулсан.

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| 1 | IDLE | insertCoin | - | READY | idleInsertCoinToReady |
| 2 | IDLE | ejectCoin | - | IDLE | idleEjectCoinIgnored |
| 3 | IDLE | turnCrank | - | IDLE | idleTurnCrankIgnored |
| 4 | IDLE | refill(n>0) | - | IDLE | idleRefillStaysIdle |
| 5 | READY | insertCoin | - | READY | readyInsertCoinIgnored |
| 6 | READY | ejectCoin | hasCoin=true | IDLE | readyEjectCoinToIdle |
| 7 | READY | turnCrank | gumballs>1 | IDLE | readyTurnCrankWithMoreThanOneToIdle |
| 8 | READY | turnCrank | gumballs==1 | SOLD_OUT | readyTurnCrankLastGumballToSoldOut |
| 9 | READY | refill(n>0) | - | READY | readyRefillStaysReady |
| 10 | SOLD_OUT | insertCoin | - | SOLD_OUT | soldOutInsertCoinIgnored |
| 11 | SOLD_OUT | ejectCoin | - | SOLD_OUT | soldOutEjectCoinIgnored |
| 12 | SOLD_OUT | turnCrank | - | SOLD_OUT | soldOutTurnCrankIgnored |
| 13 | SOLD_OUT | refill(n>0) | - | IDLE | soldOutRefillToIdle |
| 14 | Initial | new GumballMachine(n) | n>0 | IDLE | initialPositiveGumballsToIdle |
| 15 | Initial | new GumballMachine(n) | n==0 | SOLD_OUT | initialZeroGumballsToSoldOut |
| 16 | IDLE/READY | refill(n<=0) | - | Өөрчлөлтгүй | refillWithZeroOrNegativeValueIgnored |

**Тестийн үр дүн:**

`mvn clean test`

Part B-ийн `results/mvn-test-B.txt` файлд хадгалсан үр дүн:
- Нийт тест: 16
- Failure: 0
- Error: 0
- Үр дүн: BUILD SUCCESS

Эдгээр тест нь тодорхой шилжилтүүдийн ажиллагаа, төлөвийн өөрчлөлт, буцаах утга болон бөмбөлгийн тоог шалгасан. Гэхдээ бүх боломжит үйлдлийн дараалал дахь инвариантуудыг бүрэн баталж чадахгүй. Жишээлбэл, сүүлийн бөмбөлгийг гаргасны дараа `hasCoin` утгыг шалгаагүй тул энэ алдааг шилжилтийн тестүүд илрүүлээгүй.

## Part C — Загвар шалгагч (Bounded Model Checker)

Энэ хэсэгт `GumballMachine` загварын үйлдлүүдийг 5 хүртэлх алхмын дарааллаар шалгасан.

**Шалгалтад ашигласан үйлдлүүд:**
- insertCoin
- ejectCoin
- turnCrank
- refill(2)

**Эхлэх бөмбөлгийн тоо:** 0, 1, 3  
**Хамгийн их алхмын тоо:** 5  
**Нийт шалгасан гүйцэтгэл:** 4095

4 үйлдлээр 0–5 хүртэлх гүнтэй нийт 1365 дараалал үүсэж, 3 өөр эхлэх утгаар нийт 4095 гүйцэтгэл шалгагдсан.

### Шалгасан нөхцөлүүд (Invariants)

- **I1:** Бөмбөлгийн тоо 0-ээс багагүй байх.
- **I2:** `state == SOLD_OUT` байх нь `gumballs == 0` байхтай тэнцүү.
- **I3:** `hasCoin == true` байх нь `state == READY` байхтай тэнцүү.

### Шалгалтын үр дүн

`results/checker-bug.txt` файлд хадгалсан.

- Нийт гүйцэтгэл: 4095
- Зөрчил илэрсэн invariant-ийн бүртгэл: 197
- I1 болон I2: зөрчил илрээгүй
- I3: зөрчил илэрсэн
- Үр дүн: BUILD FAILURE (хүлээгдэж буй үр дүн)

**Хамгийн богино алдаатай дараалал:**

- Эхлэх бөмбөлгийн тоо: 1
- Үйлдлийн дараалал: `insertCoin → turnCrank`
- Алдаа илэрсэн алхам: 2
- Зөрчигдсөн нөхцөл: I3

Энэ алдаа нь хамгийн сүүлийн бөмбөлгийг гаргасны дараа төлөв `SOLD_OUT` болж өөрчлөгдсөн боловч `hasCoin` утга `false` болж шинэчлэгдээгүйтэй холбоотой.

Part B-ийн тест энэ алдааг илрүүлээгүй. Учир нь сүүлийн бөмбөлгийг гаргасны дараа `hasCoin` утгыг шалгаагүй байсан. Харин bounded model checker бүх сонгосон богино дарааллыг шалгах явцдаа уг зөрчлийг илрүүлсэн.

## Part D1 — Алдааг дахин шалгах тест

Part C дээр олсон хамгийн богино алдаатай дарааллыг ашиглан шинэ regression test нэмсэн.

**Дараалал:** `insertCoin → turnCrank`

Тестийн үр дүн (`results/mvn-test-regression-red.txt`):
- Нийт тест: 17
- Амжилтгүй: 1
- Алдаа: `hasCoin()` true хэвээр үлдсэн.
- Үр дүн: BUILD FAILURE

Энэ тест нь өмнө олсон алдааг дахин илрүүлсэн. Энэ үед үндсэн кодыг өөрчлөөгүй бөгөөд regression тестийг тусдаа D1 commit-оор хадгалсан.

## Part D2 — Алдааг засах ба дахин баталгаажуулах

Part C дээр илэрсэн алдааг зассан. `turnCrank()` методын хамгийн сүүлийн бөмбөлгийг гаргах үед `hasCoin` утгыг `false` болгож шинэчилсэн.

**Засварын өмнө:**
```java
} else {
    state = State.SOLD_OUT;
}
```

**Засварын дараа:**
```java
} else {
    hasCoin = false;
    state = State.SOLD_OUT;
}
```

Ингэснээр хамгийн сүүлийн бөмбөлгийг гаргасны дараа `hasCoin=false`, `state=SOLD_OUT` болж, I3 инвариант зөрчигдөхгүй болсон.

### Checker-ийн үр дүн

`mvn test -Dtest=ExplorerTest`

`results/checker-clean.txt` файлд хадгалсан.

- Нийт шалгасан гүйцэтгэл: 4095
- Зөрчил: 0
- Үр дүн: BUILD SUCCESS

### Эцсийн тестийн үр дүн

`mvn clean test`

`results/mvn-test-final.txt` файлд хадгалсан.

- ExplorerTest: 1 тест, Failure 0
- GumballMachineTest: 17 тест, Failure 0
- Нийт: 18 тест
- Failure: 0
- Error: 0
- Үр дүн: BUILD SUCCESS

### Bounded checker-ийн хязгаарлалт

Гүн 5 хүртэлх бүх дарааллыг шалгаад зөрчил илрээгүй нь програм бүрэн алдаагүй гэсэн баталгаа биш. Учир нь checker зөвхөн сонгосон эхлэх утга, үйлдлүүд болон 5 хүртэлх алхмын дарааллыг шалгасан. Илүү урт дараалал эсвэл шалгаагүй нөхцөлд өөр алдаа байж болно.

## Дүгнэлт

Энэ лабораторийн ажлаар FSM загвараас тест гаргаж, шилжилт бүрийн ажиллагааг шалгаж сурлаа. Шилжилтийн тестүүд нь тухайн үйлдэл зөв ажиллаж байгаа эсэх, төлөв зөв өөрчлөгдөж байгаа эсэхийг шалгахад хэрэгтэй. Харин invariant шалгалт нь олон үйлдлийн дарааллын дараа системийн үндсэн нөхцөлүүд зөрчигдөж байгаа эсэхийг илрүүлдэг. Энэ лабораторид bounded model checker нь хамгийн сүүлийн бөмбөлгийг гаргасны дараах `hasCoin` утгын алдааг олсон. Regression test нэмснээр уг алдааг дахин илрүүлэх боломжтой болсон. Засварын дараа 4095 гүйцэтгэлийг шалгахад зөрчил илрээгүй бөгөөд нийт 18 тест амжилттай ажилласан. TLA+ зэрэг хэрэгсэл нь системийн төлөв, үйлдэл, инвариантуудыг математик загвараар тодорхойлж, илүү том системийг илүү өргөн хүрээнд шалгах боломж олгодог.
