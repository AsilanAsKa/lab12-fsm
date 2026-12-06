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

