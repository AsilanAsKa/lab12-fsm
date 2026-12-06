# Lab 12 — Finite State Machine

**Оюутан:**    C. Асилан 
**Оюутны код:** B232270115  
**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест

## Part A — FSM диаграм

```mermaid
stateDiagram-v2
    [*] --> IDLE: new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT: new GumballMachine(n) [n == 0]

    IDLE --> READY: insertCoin [hasCoin=true] / true
    IDLE --> IDLE: ejectCoin / false
    IDLE --> IDLE: turnCrank / false
    IDLE --> IDLE: refill(n>0) / true

    READY --> READY: insertCoin / false
    READY --> IDLE: ejectCoin [hasCoin=true] / true
    READY --> IDLE: turnCrank [gumballs > 1] / true
    READY --> SOLD_OUT: turnCrank [gumballs == 1] / true
    READY --> READY: refill(n>0) / true

    SOLD_OUT --> SOLD_OUT: insertCoin / false
    SOLD_OUT --> SOLD_OUT: ejectCoin / false
    SOLD_OUT --> SOLD_OUT: turnCrank / false
    SOLD_OUT --> IDLE: refill(n>0) / true
```

## Part C — Загвар шалгагч (Bounded Model Checker)

Энэ хэсэгт GumballMachine загварын үйлдлүүдийг
5 хүртэлх алхмын дарааллаар шалгасан.

Шалгалтад ашигласан үйлдлүүд:
- insertCoin
- ejectCoin
- turnCrank
- refill(2)

Эхлэх бөмбөлгийн тоо: 0, 1, 3
Хамгийн их алхмын тоо: 5
Нийт шалгасан дараалал: 4095

### Шалгасан нөхцөлүүд (Invariants)

- I1: Бөмбөлгийн тоо 0-ээс багагүй байх.
- I2: SOLD_OUT төлөвтэй үед бөмбөлгийн тоо 0 байх.
- I3: Зоос орсон эсэх нь READY төлөвтэй тохирч байх.

### Шалгалтын үр дүн

Шалгалтаар I1 болон I2 нөхцөлүүд зөрчөөгүй.
Харин I3 нөхцөл зөрчигдсөн.

Хамгийн богино алдаатай дараалал:

- Эхлэх бөмбөлгийн тоо: 1
- Үйлдлийн дараалал: insertCoin, turnCrank
- Алдаа илэрсэн алхам: 2

Энэ алдаа нь хамгийн сүүлийн бөмбөлгийг гаргасны дараа
төлөв SOLD_OUT болж өөрчлөгдсөн боловч hasCoin утга
false болж шинэчлэгдээгүйтэй холбоотой.

Part B-ийн тест энэ алдааг илрүүлээгүй. Учир нь
сүүлийн бөмбөлгийг гаргасны дараа hasCoin утгыг
шалгаагүй байсан.

## Part D1 — Алдааг дахин шалгах тест

Part C дээр олсон хамгийн богино алдаатай дарааллыг
ашиглан шинэ regression test нэмсэн.

Дараалал: insertCoin -> turnCrank

Тестийн үр дүн:
- Нийт тест: 17
- Амжилтгүй: 1
- Алдаа: hasCoin() true хэвээр үлдсэн.
- Үр дүн: BUILD FAILURE

Энэ тест нь өмнө олсон алдааг дахин илрүүлж чадсан.
Одоогоор үндсэн кодыг өөрчлөөгүй.