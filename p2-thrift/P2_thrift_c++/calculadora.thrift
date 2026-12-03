namespace cpp Calculadora

struct DummyStruct {
    1: i32 dummyField
}

service Calculadora {
    void ping(),
    i32 suma(1:i32 num1, 2:i32 num2),
    i32 resta(1:i32 num1, 2:i32 num2),
    i32 multiplicacion(1:i32 num1, 2:i32 num2),
    i32 division(1:i32 num1, 2:i32 num2),
    i32 factorial(1:i32 num1),
    i32 mcd(1:i32 num1, 2:i32 num2, 3:i32 num3, 4:i32 num4),
    i32 mcm(1:i32 num1, 2:i32 num2, 3:i32 num3, 4:i32 num4)
}
